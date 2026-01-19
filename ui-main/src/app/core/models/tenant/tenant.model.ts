import { ILocation } from '@app/core/models/location/location.model';
import { ICategory } from '@app/core/models/category/category.model';

export interface ITenantApi {
  id: string;
  name: string;
  allowedLocations: number;
  allowedRooms: number;
  accountFirstName: string;
  accountLastName: string;
  contactPhone: string;
  accountEmail: string;
  enabled: boolean;
  billingAddress: string;
  initialPassword: string;
  language: string;
  vatId: string;
}

export interface ITenant {
  id: string;
  name: string;
  onboardingComplete: boolean;
  allowedLocations: number;
  categories: ICategory[];
  locations: ILocation[]
}

export interface ITenantItem {
  id: string;
  name: string;
  locationCount: number;
  roomCount: number;
  contactPersonFirstName: string;
  contactPersonLastName: string;
  contactEmail: string;
  enabled: boolean;
  demoAccount: boolean;
}

export interface ITenantProfile {
  name: string;
  contactFirstName: string;
  contactLastName: string;
  contactEmail: string;
  contactPhone: string;
  vatId: string;
  billingAddress: string;
}
