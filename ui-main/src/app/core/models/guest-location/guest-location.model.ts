import { IApiDropdownItem } from '@app/core/models/dropdown/dropdown-item.model';

export interface IGuestLocation {
  categories: IApiDropdownItem[];
  logo: {
    logoImageName: string;
    logoImageType: string;
    logoImageContent: string;
  }
}
