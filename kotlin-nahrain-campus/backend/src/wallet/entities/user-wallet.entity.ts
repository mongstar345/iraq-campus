import { Entity, Column, PrimaryGeneratedColumn, OneToOne, JoinColumn, CreateDateColumn, UpdateDateColumn, OneToMany } from 'typeorm';
import { User } from '../../auth/entities/user.entity';
import { WalletTransaction } from './wallet-transaction.entity';

@Entity('user_wallets')
export class UserWallet {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @OneToOne(() => User)
  @JoinColumn({ name: 'user_id' })
  user: User;

  @Column('decimal', { precision: 10, scale: 2, default: 0.00 })
  balance: number;

  @Column('decimal', { precision: 10, scale: 2, default: 0.00 })
  pendingBalance: number; // For sales not yet completed

  @Column({ default: true })
  isActive: boolean;

  @OneToMany(() => WalletTransaction, transaction => transaction.user)
  transactions: WalletTransaction[];

  @CreateDateColumn()
  createdAt: Date;

  @UpdateDateColumn()
  updatedAt: Date;
}
