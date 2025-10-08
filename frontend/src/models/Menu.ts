export interface Menu {
  id: number;
  name: string;
  description?: string;
  price: number;
  disponibility: boolean;
}

// Modelo para ingredientes
export interface Ingredient {
  id: number;
  name: string;
  quantity: number;
}
