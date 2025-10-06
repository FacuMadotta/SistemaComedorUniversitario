export interface Menu {
  id: number;
  name: string;
  description?: string;
  price: number;
  disponibility: boolean;
  timeToCook: string; // formato "HH:mm:ss"
}
