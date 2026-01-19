export interface IFloorApi {
  floorName: string;
  roomStartNumber: number;
  roomEndNumber: number;
}

export interface IFloor {
  name: string;
  roomStartNumber: string;
  roomEndNumber: string;
}

export interface IFloorSetup {
  floorName: string;
  roomStartNumber: string;
  roomEndNumber: string;
}
export type ExcludeFloorName<T> = Exclude<keyof T, 'name'>;
