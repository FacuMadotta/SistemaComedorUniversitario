import { Menu } from "../models/Menu";

const API_URL = import.meta.env.VITE_API_URL || "http://localhost:20300/api";

export async function getMenus(): Promise<Menu[]> {
  const response = await fetch(`${API_URL}/menu`);
  if (!response.ok) {
    throw new Error(`Error fetching menus: ${response.statusText}`);
  }
  return response.json();
}

export async function createMenu(menu: Omit<Menu, "id">): Promise<Menu> {
  const response = await fetch(`${API_URL}/menu`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(menu),
  });

  if (!response.ok) {
    throw new Error(`Error creating menu: ${response.statusText}`);
  }

  return response.json();
}

