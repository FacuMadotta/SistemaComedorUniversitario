import { useEffect, useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useUserInfo } from "@/services/AuthUtils";
import { useAccessTokenGetter } from "@/services/TokenContext";
import { getUserById } from "@/services/UserServices";

interface UserData {
  username: string;
  role: string;
  name: string;
  surname: string;
  age: number;
  direction: string;
  profile_image: string;
}

export default function UserProfile() {
  const userInfo = useUserInfo();
  const getAccessToken = useAccessTokenGetter();

  const [userData, setUserData] = useState<UserData | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isDarkMode, setIsDarkMode] = useState(false);

  useEffect(() => {
    // Detecta modo oscuro
    const darkModeQuery = window.matchMedia("(prefers-color-scheme: dark)");
    setIsDarkMode(darkModeQuery.matches);

    const handleChange = (e: MediaQueryListEvent) => {
      setIsDarkMode(e.matches);
    };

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
      } catch {
        setError("No se pudo cargar la información del usuario");
      } finally {
        setLoading(false);
      }
    };

    loadUser();
  }, [userInfo?.id, getAccessToken]);

  if (loading) return <CommonLayout><p>Cargando datos del usuario...</p></CommonLayout>;
  if (error) return <CommonLayout><p style={{ color: "red" }}>{error}</p></CommonLayout>;
  if (!userData) return <CommonLayout><p>No se encontró la información del usuario.</p></CommonLayout>;

  // Colores según tema
  const cardBgColor = isDarkMode ? "#1e1e1e" : "#f7f7f7";
  const textColor = isDarkMode ? "#f0f0f0" : "#000";
  const shadowColor = isDarkMode ? "rgba(255,255,255,0.1)" : "rgba(0,0,0,0.1)";

  return (
    <CommonLayout>
      <div style={{ maxWidth: "600px", margin: "2rem auto", textAlign: "center" }}>
        <h1 style={{ color: textColor }}>Mi Perfil</h1>

        <div
          style={{
            borderRadius: "12px",
            padding: "2rem",
            backgroundColor: cardBgColor,
            boxShadow: `0 2px 5px ${shadowColor}`,
          }}
        >
          <img
            src={userData.profile_image}
            alt="Foto de perfil"
            style={{
              width: "120px",
              height: "120px",
              borderRadius: "50%",
              objectFit: "cover",
              marginBottom: "1rem",
            }}
          />
          <h2 style={{ color: textColor }}>{userData.name} {userData.surname}</h2>
          <p style={{ color: textColor }}><strong>Usuario:</strong> {userData.username}</p>
          <p style={{ color: textColor }}>
            <strong>Rol:</strong> {userData.role === "ROLE_ADMIN" ? "Administrador" : "Usuario"}
          </p>
          <p style={{ color: textColor }}><strong>Edad:</strong> {userData.age}</p>
          <p style={{ color: textColor }}><strong>Dirección:</strong> {userData.direction}</p>
        </div>
      </div>
    </CommonLayout>
  );
}
