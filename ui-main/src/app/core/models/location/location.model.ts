import { IFloor, IFloorSetup } from '@app/core/models/floor/floor.model';

export interface ILocation {
  id: string;
  name: string;
  logoImageName: null;
  logoImageType: null;
  logoImageContent: null;
  logo?: string;
  categories: any[];
  floors: IFloor[];
  floorsSetup: IFloorSetup[];
}

export interface ILocationItem {
  categoryId: string;
  id: number;
  locationId: string;
}

export interface ILocationImageApi {
  logoImageName: string;
  logoImageType: string;
  logoImageContent: string;
}
