import { Injectable, NotFoundException, BadRequestException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository, DataSource } from 'typeorm';
import { Listing, ListingStatus } from './entities/listing.entity';
import { Order, OrderStatus } from './entities/order.entity';
import { CreateListingDto } from './dto/create-listing.dto';
import { WalletService } from '../wallet/services/wallet.service';
import { User } from '../auth/entities/user.entity';

@Injectable()
export class MarketplaceService {
  constructor(
    @InjectRepository(Listing)
    private listingRepo: Repository<Listing>,
    @InjectRepository(Order)
    private orderRepo: Repository<Order>,
    private walletService: WalletService,
    private dataSource: DataSource,
  ) {}

  async create(sellerId: string, dto: CreateListingDto): Promise<Listing> {
    const listing = this.listingRepo.create({
      seller: { id: sellerId },
      ...dto,
      status: ListingStatus.ACTIVE,
    });
    return this.listingRepo.save(listing);
  }

  async findAllActiveListings(page: number, limit: number, category?: string, search?: string) {
    const queryBuilder = this.listingRepo.createQueryBuilder('listing')
      .leftJoinAndSelect('listing.seller', 'seller')
      .where('listing.status = :status', { status: ListingStatus.ACTIVE });

    if (category) {
      queryBuilder.andWhere('listing.category = :category', { category });
    }

    if (search) {
      queryBuilder.andWhere('(listing.title ILIKE :search OR listing.description ILIKE :search)', { search: `%${search}%` });
    }

    queryBuilder.skip((page - 1) * limit).take(limit);
    
    return queryBuilder.getManyAndCount();
  }

  async findOne(id: string): Promise<Listing> {
    const listing = await this.listingRepo.findOne({ 
      where: { id },
      relations: ['seller']
    });
    if (!listing) throw new NotFoundException('Listing not found');
    return listing;
  }

  async findBySeller(sellerId: string): Promise<Listing[]> {
    return this.listingRepo.find({ 
      where: { seller: { id: sellerId } },
      order: { createdAt: 'DESC' }
    });
  }

  /**
   * Purchase a listing
   * 1. Create Order
   * 2. Deduct money from buyer
   * 3. Hold money (or mark as pending for seller)
   * 4. Mark listing as sold (optional depending on flow)
   */
  async purchaseListing(buyerId: string, listingId: string): Promise<Order> {
    const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const listing = await this.listingRepo.findOne({ where: { id: listingId }, relations: ['seller'] });
      if (!listing || listing.status !== ListingStatus.ACTIVE) {
        throw new NotFoundException('Listing not found or not active');
      }

      if (listing.seller.id === buyerId) {
        throw new BadRequestException('Cannot buy your own listing');
      }

      // Calculate amounts
      const totalPrice = parseFloat(listing.price.toString());
      const platformFee = listing.platformFee;
      const sellerNetAmount = listing.netSellerAmount;

      // Process payment from buyer
      const paymentTx = await this.walletService.processPayment(
        buyerId, 
        totalPrice, 
        `order_${listingId}`, 
        `Purchase of ${listing.title}`
      );

      // Create Order
      const order = this.orderRepo.create({
        listing,
        buyer: { id: buyerId },
        totalPrice,
        platformFee,
        sellerNetAmount,
        status: OrderStatus.PAID,
        paymentTransaction: paymentTx
      });

      // Update Listing Status to SOLD
      listing.status = ListingStatus.SOLD;

      await queryRunner.manager.save(order);
      await queryRunner.manager.save(listing);

      // Note: Seller payout happens when order is marked as COMPLETED by admin/buyer confirmation
      // For now, we just hold the money in the platform account implicitly by not paying out yet

      await queryRunner.commitTransaction();
      return order;
    } catch (error) {
      await queryRunner.rollbackTransaction();
      throw error;
    } finally {
      await queryRunner.release();
    }
  }

  async completeOrder(orderId: string): Promise<Order> {
     const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const order = await this.orderRepo.findOne({ where: { id: orderId }, relations: ['listing'] });
      if (!order) throw new NotFoundException('Order not found');
      
      if (order.status !== OrderStatus.PAID) {
         throw new BadRequestException('Order not in payable state');
      }

      // Payout to seller
      await this.walletService.processPayout(
        order.listing.seller.id,
        parseFloat(order.sellerNetAmount.toString()),
        orderId,
        `Payout for sale of ${order.listing.title}`
      );

      order.status = OrderStatus.COMPLETED;
      await queryRunner.manager.save(order);

      await queryRunner.commitTransaction();
      return order;
    } catch (error) {
      await queryRunner.rollbackTransaction();
      throw error;
    } finally {
      await queryRunner.release();
    }
  }
}
