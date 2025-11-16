import { useEffect, useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useUserInfo } from "@/services/AuthUtils";
import { useAccessTokenGetter } from "@/services/TokenContext";
import { getUserById, updateUser } from "@/services/UserServices";
import { UpdateUserSchema } from "@/models/UpdateUser"

interface UserData {
  username: string;
  role: string;
  name: string;
  surname: string;
  age: number;
  direction: string;
  profile_image: string;
}

function fileToBase64(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result as string);
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });
}

export default function UserProfile() {
  const userInfo = useUserInfo();
  const getAccessToken = useAccessTokenGetter();

  const [userData, setUserData] = useState<UserData | null>(null);
  const [editData, setEditData] = useState<UserData | null>(null);

  const [editing, setEditing] = useState<string | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [isDarkMode, setIsDarkMode] = useState(false);

  useEffect(() => {
    const darkModeQuery = window.matchMedia("(prefers-color-scheme: dark)");
    setIsDarkMode(darkModeQuery.matches);

    const handleChange = (e: MediaQueryListEvent) => setIsDarkMode(e.matches);
    darkModeQuery.addEventListener("change", handleChange);
    return () => darkModeQuery.removeEventListener("change", handleChange);
  }, []);

  useEffect(() => {
    const loadUser = async () => {
      try {
        if (!userInfo?.id) {
          setError("Usuario no autenticado");
          setLoading(false);
          return;
        }

        const token = await getAccessToken();
        const data = await getUserById(token);

        setUserData(data);
        setEditData({ ...data });
      } catch {
        setError("No se pudo cargar la información del usuario");
      } finally {
        setLoading(false);
      }
    };

    loadUser();
  }, [userInfo?.id, getAccessToken]);

  const handleSave = async () => {
    if (!editData) return;

    try {
      const token = await getAccessToken();
      const body: any = {};

      const parsed = UpdateUserSchema.safeParse(editData);

      if (!parsed.success) {
        const msgs = parsed.error.issues.map((issue) => {
          const field = String(issue.path[0]);
          return `${field}: ${issue.message}`;
        });
      
        setMessage(
          "Revisá los datos ingresados:\n" +
          msgs.join("\n")
        );
      
        setTimeout(() => setMessage(null), 4000);
        return;
      }

      if (editData.username !== userData?.username) body.username = editData.username;
      if (editData.direction !== userData?.direction) body.direction = editData.direction;
      if (editData.age !== userData?.age) body.age = editData.age;
      if (editData.profile_image !== userData?.profile_image)
        body.profile_image = editData.profile_image;      

      await updateUser(token, body);

      setUserData(editData);
      setEditing(null);
      setMessage("Datos actualizados correctamente");
      setTimeout(() => setMessage(null), 2500);
    } catch (error: any) {
      const errMsg = error instanceof Error ? error.message : String(error);
      setMessage(errMsg || "No se pudo actualizar el usuario.");
      setTimeout(() => setMessage(null), 2500);
    }
  };

  if (loading) return <CommonLayout><p>Cargando datos...</p></CommonLayout>;
  if (error) return <CommonLayout><p style={{ color: "red" }}>{error}</p></CommonLayout>;
  if (!userData || !editData) return <CommonLayout><p>No se encontró información del usuario</p></CommonLayout>;

  const cardBgColor = isDarkMode ? "#1e1e1e" : "#f7f7f7";
  const textColor = isDarkMode ? "#f0f0f0" : "#000";
  const shadowColor = isDarkMode ? "rgba(255,255,255,0.1)" : "rgba(0,0,0,0.1)";

  const PencilIcon = (color: string) => (
    <svg xmlns="http://www.w3.org/2000/svg" fill="none"
      viewBox="0 0 24 24" strokeWidth="1.5" stroke={color}
      style={{ width: 18, height: 18 }}>
      <path strokeLinecap="round" strokeLinejoin="round"
        d="M16.862 3.487a2.25 2.25 0 013.182 3.182L8.715 17.998a4.5 4.5 0 01-1.897 1.13l-3.018.86a.75.75 0 01-.927-.927l.86-3.018a4.5 4.5 0 011.13-1.897L16.862 3.487z" />
    </svg>
  );

  return (
    <CommonLayout>
      <div style={{ maxWidth: "600px", margin: "2rem auto", textAlign: "center" }}>
        <h1 style={{ color: textColor }}>Mi Perfil</h1>

        <div style={{
          borderRadius: "12px",
          padding: "2rem",
          backgroundColor: cardBgColor,
          boxShadow: `0 2px 5px ${shadowColor}`,
        }}>

          <div style={{ position: "relative", display: "inline-block" }}>
            <img
              src={editData.profile_image}
              alt="Foto"
              style={{
                width: "120px",
                height: "120px",
                borderRadius: "50%",
                objectFit: "cover",
                marginBottom: "1rem",
              }}
            />

              <input
                id="fileInput"
                type="file"
                accept="image/*"
                style={{ display: "none" }}
                onChange={async (e) => {
                  if (!e.target.files?.length) return;
                  const file = e.target.files[0];

                  const base64 = await fileToBase64(file);

                  setEditData({ ...editData, profile_image: base64 });
                }}
              />

            <button
              onClick={() => document.getElementById("fileInput")?.click()}
              style={{
                position: "absolute",
                bottom: 10,
                right: 10,
                background: "rgba(0,0,0,0.6)",
                borderRadius: "50%",
                padding: "6px",
                cursor: "pointer",
              }}
            >
              {PencilIcon("#fff")}
            </button>
          </div>

          <h2 style={{ color: textColor }}>{userData.name} {userData.surname}</h2>

          <div style={{ display: "flex", justifyContent: "center", gap: 8, alignItems: "center" }}>
            {editing === "username" ? (
              <input
                type="email"
                value={editData.username}
                onChange={(e) => setEditData({ ...editData, username: e.target.value })}
                onBlur={() => setEditing(null)}
                autoFocus
                style={{ padding: 6 }}
              />
            ) : (
              <>
                <p style={{ color: textColor }}><strong>Email: </strong>{editData.username}</p>
                <button onClick={() => setEditing("username")} style={{ padding: 4 }}>
                  {PencilIcon(textColor)}
                </button>
              </>
            )}
          </div>

          <p style={{ color: textColor }}>
            <strong>Rol: </strong>
            {userData.role === "ROLE_ADMIN"
              ? "Administrador"
              : userData.role === "ROLE_CHEF"
              ? "Cocinero"
              : "Usuario"}
          </p>

          <div style={{ display: "flex", justifyContent: "center", gap: 8, alignItems: "center" }}>
            {editing === "age" ? (
              <input
                type="number"
                min={0}
                value={editData.age}
                onChange={(e) =>
                  setEditData({ ...editData, age: Math.max(0, Number(e.target.value)) })
                }
                onBlur={() => setEditing(null)}
                autoFocus
                style={{ padding: 6 }}
              />
            ) : (
              <>
                <p style={{ color: textColor }}><strong>Edad: </strong>{editData.age}</p>
                <button onClick={() => setEditing("age")} style={{ padding: 4 }}>
                  {PencilIcon(textColor)}
                </button>
              </>
            )}
          </div>

          <div style={{ display: "flex", justifyContent: "center", gap: 8, alignItems: "center" }}>
            {editing === "direction" ? (
              <input
                type="text"
                value={editData.direction}
                onChange={(e) => setEditData({ ...editData, direction: e.target.value })}
                onBlur={() => setEditing(null)}
                autoFocus
                style={{ padding: 6 }}
              />
            ) : (
              <>
                <p style={{ color: textColor }}><strong>Dirección: </strong>{editData.direction}</p>
                <button onClick={() => setEditing("direction")} style={{ padding: 4 }}>
                  {PencilIcon(textColor)}
                </button>
              </>
            )}
          </div>

          <button
            onClick={handleSave}
            style={{
              marginTop: 20,
              padding: "10px 20px",
              backgroundColor: "#007bff",
              color: "#fff",
              borderRadius: "6px",
              cursor: "pointer"
            }}
          >
            Guardar cambios
          </button>

          {message && (
            <p style={{ color: message.includes("correctamente") ? "green" : "red", marginBottom: 20 }}>
              {message}
            </p>
          )}
        </div>
      </div>
    </CommonLayout>
  );
}
