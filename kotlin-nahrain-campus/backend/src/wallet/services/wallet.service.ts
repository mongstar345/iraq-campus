import { Injectable, NotFoundException, BadRequestException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository, DataSource } from 'typeorm';
import { UserWallet } from './entities/user-wallet.entity';
import { WalletTransaction, TransactionType, TransactionStatus } from './entities/wallet-transaction.entity';
import { User } from '../auth/entities/user.entity';

@Injectable()
export class WalletService {
  constructor(
    @InjectRepository(UserWallet)
    private walletRepo: Repository<UserWallet>,
    @InjectRepository(WalletTransaction)
    private transactionRepo: Repository<WalletTransaction>,
    private dataSource: DataSource,
  ) {}

  async getOrCreateWallet(user: User): Promise<UserWallet> {
    let wallet = await this.walletRepo.findOne({ where: { user: { id: user.id } } });
    if (!wallet) {
      wallet = this.walletRepo.create({ user, balance: 0, pendingBalance: 0 });
      await this.walletRepo.save(wallet);
    }
    return wallet;
  }

  async getBalance(userId: string): Promise<number> {
    const wallet = await this.getOrCreateWallet({ id: userId } as User);
    return parseFloat(wallet.balance.toString());
  }

  /**
   * Process a deposit (e.g., from external payment gateway)
   */
  async deposit(userId: string, amount: number, description: string, referenceId?: string): Promise<WalletTransaction> {
    if (amount <= 0) throw new BadRequestException('Amount must be positive');

    const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const wallet = await this.getOrCreateWallet({ id: userId } as User);
      
      const newBalance = parseFloat(wallet.balance.toString()) + amount;
      
      const transaction = this.transactionRepo.create({
        user: { id: userId },
        type: TransactionType.DEPOSIT,
        amount: amount,
        balanceAfter: newBalance,
        status: TransactionStatus.COMPLETED,
        description,
        referenceId,
        metadata: { source: 'deposit' }
      });

      wallet.balance = newBalance;

      await queryRunner.manager.save(transaction);
      await queryRunner.manager.save(wallet);

      await queryRunner.commitTransaction();
      return transaction;
    } catch (error) {
      await queryRunner.rollbackTransaction();
      throw error;
    } finally {
      await queryRunner.release();
    }
  }

  /**
   * Process a payment (buying something)
   * Deducts from buyer, marks order as paid
   */
  async processPayment(buyerId: string, amount: number, orderId: string, description: string): Promise<WalletTransaction> {
    if (amount <= 0) throw new BadRequestException('Amount must be positive');

    const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const wallet = await this.getOrCreateWallet({ id: buyerId } as User);
      
      const currentBalance = parseFloat(wallet.balance.toString());
      if (currentBalance < amount) {
        throw new BadRequestException('Insufficient funds');
      }

      const newBalance = currentBalance - amount;

      const transaction = this.transactionRepo.create({
        user: { id: buyerId },
        type: TransactionType.PAYMENT,
        amount: -amount, // Negative for debit
        balanceAfter: newBalance,
        status: TransactionStatus.COMPLETED,
        description,
        referenceId: orderId,
        metadata: { type: 'marketplace_purchase', orderId }
      });

      wallet.balance = newBalance;

      await queryRunner.manager.save(transaction);
      await queryRunner.manager.save(wallet);

      await queryRunner.commitTransaction();
      return transaction;
    } catch (error) {
      await queryRunner.rollbackTransaction();
      throw error;
    } finally {
      await queryRunner.release();
    }
  }

  /**
   * Process a payout to seller (after order completion)
   * Moves money from platform hold to seller's available balance
   */
  async processPayout(sellerId: string, amount: number, orderId: string, description: string): Promise<WalletTransaction> {
     if (amount <= 0) throw new BadRequestException('Amount must be positive');

    const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const wallet = await this.getOrCreateWallet({ id: sellerId } as User);
      
      const newBalance = parseFloat(wallet.balance.toString()) + amount;

      const transaction = this.transactionRepo.create({
        user: { id: sellerId },
        type: TransactionType.PAYOUT,
        amount: amount,
        balanceAfter: newBalance,
        status: TransactionStatus.COMPLETED,
        description,
        referenceId: orderId,
        metadata: { type: 'marketplace_sale', orderId }
      });

      wallet.balance = newBalance;

      await queryRunner.manager.save(transaction);
      await queryRunner.manager.save(wallet);

      await queryRunner.commitTransaction();
      return transaction;
    } catch (error) {
      await queryRunner.rollbackTransaction();
      throw error;
    } finally {
      await queryRunner.release();
    }
  }
  
  async getTransactions(userId: string, limit: number = 20, offset: number = 0): Promise<WalletTransaction[]> {
     return this.transactionRepo.find({
       where: { user: { id: userId } },
       order: { createdAt: 'DESC' },
       take: limit,
       skip: offset
     });
  }
}
