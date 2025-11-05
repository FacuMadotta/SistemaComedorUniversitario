export interface Menu {
  id: number;
  name: string;
  description?: string;
  category?: string;
  price: number;
  disponibility: boolean;
  estimatedTime: number; 
  stockItems?: Stock[];
}

// Modelo para ingredientes
export interface Ingredient {
  id: number;
  name: string;
  quantity: number;
}

// Modelo para la relación Stock (menu-ingrediente con cantidad)
export interface Stock {
  id: number;
  ingredient: Ingredient;
  quantity: number;
  menu: Menu;
}
