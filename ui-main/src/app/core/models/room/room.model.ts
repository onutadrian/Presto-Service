export interface IRoom {
  active: boolean;
  floor: {
    id: number;
    name: string;
    rooms: IRoom[];
  }
  id: number;
  name: string;
  qrCode: string;
}
