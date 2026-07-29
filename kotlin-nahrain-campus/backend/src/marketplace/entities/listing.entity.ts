import { Entity, Column, PrimaryGeneratedColumn, ManyToOne, JoinColumn, OneToMany, CreateDateColumn, UpdateDateColumn } from 'typeorm';
import { User } from '../../auth/entities/user.entity';
import { Order } from './order.entity';

export enum ListingStatus {
  ACTIVE = 'active',
  SOLD = 'sold',
  INACTIVE = 'inactive',
  BANNED = 'banned'
}

@Entity('marketplace_listings')
export class Listing {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ManyToOne(() => User, user => user.listings)
  @JoinColumn({ name: 'seller_id' })
  seller: User;

  @Column()
  title: string;

  @Column('text')
  description: string;

  @Column('decimal', { precision: 10, scale: 2 })
  price: number;

  @Column('decimal', { precision: 10, scale: 2, default: 0.20 })
  platformCommissionRate: number; // 20% default

  @Column({ type: 'enum', enum: ListingStatus, default: ListingStatus.ACTIVE })
  status: ListingStatus;

  @Column('jsonb', { nullable: true })
  images: string[];

  @Column('jsonb', { nullable: true })
  attributes: Record<string, any>; // e.g., condition, category specifics

  @Column({ nullable: true })
  category: string;

  @Column({ nullable: true })
  subcategory: string;

  @Column({ name: 'university_id', nullable: true })
  universityId: string | null; // For multi-tenancy isolation if needed

  @OneToMany(() => Order, order => order.listing)
  orders: Order[];

  @CreateDateColumn()
  createdAt: Date;

  @UpdateDateColumn()
  updatedAt: Date;

  get netSellerAmount(): number {
    return this.price * (1 - this.platformCommissionRate);
  }

  get platformFee(): number {
    return this.price * this.platformCommissionRate;
  }
}
