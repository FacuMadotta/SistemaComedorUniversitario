import { Menu } from "../models/Menu";

const API_URL = import.meta.env.VITE_API_URL || "http://localhost:20300/api";

export async function getMenus(): Promise<Menu[]> {
  const response = await fetch(`${API_URL}/menus`);
  if (!response.ok) {
    throw new Error(`Error fetching menus: ${response.statusText}`);
  }
  return response.json();
}
