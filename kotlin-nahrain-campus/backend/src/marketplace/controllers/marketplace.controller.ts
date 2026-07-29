import { Controller, Get, Post, Body, Param, UseGuards, Request, Query } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { MarketplaceService } from '../services/marketplace.service';
import { CreateListingDto } from '../dto/create-listing.dto';
import { AuthGuard } from '@nestjs/passport';

@ApiTags('Marketplace')
@Controller('marketplace')
@UseGuards(AuthGuard('jwt'))
@ApiBearerAuth()
export class MarketplaceController {
  constructor(private readonly marketplaceService: MarketplaceService) {}

  @Get('listings')
  @ApiOperation({ summary: 'Get all active listings' })
  async getListings(
    @Query('page') page: number = 1,
    @Query('limit') limit: number = 20,
    @Query('category') category?: string,
    @Query('search') search?: string
  ) {
    return this.marketplaceService.findAllActiveListings(page, limit, category, search);
  }

  @Get('listings/:id')
  @ApiOperation({ summary: 'Get a specific listing' })
  async getListing(@Param('id') id: string) {
    return this.marketplaceService.findOne(id);
  }

  @Post('listings')
  @ApiOperation({ summary: 'Create a new listing' })
  async createListing(@Request() req, @Body() createListingDto: CreateListingDto) {
    return this.marketplaceService.create(req.user.id, createListingDto);
  }

  @Post('listings/:id/purchase')
  @ApiOperation({ summary: 'Purchase a listing' })
  async purchaseListing(@Request() req, @Param('id') id: string) {
    return this.marketplaceService.purchaseListing(req.user.id, id);
  }
  
  @Get('my-listings')
  @ApiOperation({ summary: 'Get current user listings' })
  async getMyListings(@Request() req) {
     return this.marketplaceService.findBySeller(req.user.id);
  }
}
