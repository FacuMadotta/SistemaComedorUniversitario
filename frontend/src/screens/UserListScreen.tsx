import { useMemo, useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useAccessTokenGetter } from "@/services/TokenContext";
import { getUsers, updateUserRole } from "@/services/UserServices";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";

type User = {
  id: number;
  name: string;
  surname: string;
  username: string;
  role: string;
};

const getRoleDisplayName = (role: string): string => {
  const roleMap: Record<string, string> = {
    ROLE_USER: "Usuario",
    ROLE_CHEF: "Chef",
    ROLE_ADMIN: "Administrador",
  };
  return roleMap[role] || role;
};

export default function UserListScreen() {
  const getAccessToken = useAccessTokenGetter();
  const queryClient = useQueryClient();

  const [filter, setFilter] = useState("");

  const usersQuery = useQuery({
    queryKey: ["users"],
    queryFn: async (): Promise<User[]> => {
      const token = await getAccessToken();
      return getUsers(token);
    },
  });

  const changeRole = useMutation({
    mutationFn: async ({ userId, role }: { userId: number; role: string }) => {
      const token = await getAccessToken();
      return updateUserRole(token, { userId, role });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["users"] });
      alert("Rol actualizado correctamente");
    },
    onError: (err: any) => {
      console.error(err);
      alert("Error al actualizar el rol");
    },
  });

  const filtered = useMemo(() => {
    const q = filter.trim().toLowerCase();
    if (!q) return usersQuery.data ?? [];
    return (usersQuery.data ?? []).filter((u) =>
      `${u.name} ${u.surname}`.toLowerCase().includes(q) || u.username.toLowerCase().includes(q),
    );
  }, [filter, usersQuery.data]);

  const handleSetRole = (userId: number, role: string) => {
    if (!confirm("¿Seguro que desea cambiar el rol de este usuario?")) return;
    changeRole.mutate({ userId, role });
  };

  if (usersQuery.isError) {
    return (
      <CommonLayout>
        <div style={{ padding: "1.5rem", color: "red" }}>
          Error al cargar los usuarios.
        </div>
      </CommonLayout>
    );
  }

  return (
    <CommonLayout>
      <div style={{ padding: "1.5rem" }}>
        <h1>Listado de usuarios</h1>

        <div style={{ margin: "1rem 0", display: "flex", gap: "0.5rem", alignItems: "center" }}>
          <input
            placeholder="Filtrar por nombre, apellido o usuario"
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
            style={{ padding: "0.5rem", flex: 1 }}
          />
          <button onClick={() => setFilter("")}>Limpiar</button>
        </div>

        {usersQuery.isLoading && <div>Cargando usuarios...</div>}

        {!usersQuery.isLoading && (filtered.length === 0 ? (
          <div>No se encontraron usuarios.</div>
        ) : (
          <div style={{ 
            display: "flex",
            flexWrap: "wrap",
            gap: "0.75rem",
            width: "100%", }}>
            {filtered.map((u) => (
              <div
                key={u.id}
                style={{
                  border: "1px solid #ddd",
                  padding: "0.75rem",
                  borderRadius: 8,
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                  boxSizing: "border-box",
                  flex: "0 0 260px",    
                  maxWidth: "100%",
                }}
              >
                <div>
                  <div style={{ fontWeight: 600 }}>{u.name} {u.surname}</div>
                  <div style={{ color: "#555" }}>{u.username}</div>
                  <div style={{ marginTop: 6, fontSize: "0.9rem" }}>Rol: {getRoleDisplayName(u.role)}</div>
                </div>

                <div style={{ display: "flex", gap: "0.5rem" }}>
                  <button
                    onClick={() => handleSetRole(u.id, "ROLE_CHEF")}
                    disabled={u.role === "ROLE_CHEF" || changeRole.isPending}
                    style={{ padding: "0.5rem 0.75rem" }}
                  >
                    Hacer Chef
                  </button>

                  <button
                    onClick={() => handleSetRole(u.id, "ROLE_USER")}
                    disabled={u.role === "ROLE_USER" || changeRole.isPending}
                    style={{ padding: "0.5rem 0.75rem" }}
                  >
                    Hacer Usuario
                  </button>
                </div>
              </div>
            ))}
          </div>
        ))}
      </div>
    </CommonLayout>
  );
}
