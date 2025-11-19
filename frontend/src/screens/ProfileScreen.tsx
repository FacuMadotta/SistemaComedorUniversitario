import React, { useEffect, useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useUserInfo } from "@/services/AuthUtils";
import { useAccessTokenGetter } from "@/services/TokenContext";
import { getUserById, updateUser, changePassword, cancelEmailChange } from "@/services/UserServices"; // Import cancelEmailChange
import { useEmailConfirmation } from "@/hooks/useEmailConfirmation";
import ConfirmEmailModal from "@/components/ConfirmEmailModal/ConfirmEmailModal";
import { UpdateUserSchema } from "@/models/UpdateUser";
import defaultProfileImage from "@/imgs/default_profile_image.png";

interface UserData {
  username: string;
  role: string;
  name: string;
  surname: string;
  age: number;
  direction: string;
  profile_image: string;
  pending_username?: string;
}

const DEFAULT_PROFILE_IMAGE = defaultProfileImage;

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
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPasswordInput, setNewPasswordInput] = useState("");
  const [newPasswordConfirm, setNewPasswordConfirm] = useState("");
  const [pwLoading, setPwLoading] = useState(false);
  const [pwError, setPwError] = useState<string | null>(null);
  const [pwSuccess, setPwSuccess] = useState<string | null>(null);
  const [showPwForm, setShowPwForm] = useState(false);
  const [confirmModalOpen, setConfirmModalOpen] = useState(false);
  const { status: confirmStatus, error: confirmError, start: startConfirm, stop: stopConfirm, resend: resendConfirmation } = useEmailConfirmation();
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

        if (data.pending_username && data.pending_username !== "") {
          setConfirmModalOpen(true);
          startConfirm(data.pending_username, getAccessToken, { intervalMs: 3000, timeoutMs: 1000 * 60 * 5 }, () => {
            setTimeout(() => {
              setConfirmModalOpen(false);
              setMessage("Email confirmado correctamente");
              setTimeout(() => setMessage(null), 5000);
              loadUser();
            }, 2500);
          });
        }

      } catch {
        setError("No se pudo cargar la información del usuario");
      } finally {
        setLoading(false);
      }
    };

    loadUser();
  }, [userInfo?.id, getAccessToken, startConfirm]);

  const handleSave = async () => {
    if (!editData || !userData) return;

    const pwWantsChange = showPwForm && (currentPassword || newPasswordInput || newPasswordConfirm);

    if (!(editData.username !== userData.username ||
          editData.direction !== userData.direction ||
          editData.age !== userData.age ||
          editData.profile_image !== userData.profile_image) && !pwWantsChange) return;

    try {
      const token = await getAccessToken();
      const body: any = {};

      const parsed = UpdateUserSchema.safeParse(editData);

      if (!parsed.success) {
        const msgs = parsed.error.issues.map((issue: any) => {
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

      if (editData.username !== userData.username) body.username = editData.username;
      if (editData.direction !== userData.direction) body.direction = editData.direction;
      if (editData.age !== userData.age) body.age = editData.age;
      if (editData.profile_image !== userData.profile_image)
        body.profile_image = editData.profile_image;

      await updateUser(token, body);

      if (editData.username !== userData.username) {
        setUserData(editData);
        setEditing(null);
        setConfirmModalOpen(true);

        startConfirm(editData.username, getAccessToken, { intervalMs: 3000, timeoutMs: 1000 * 60 * 5 }, () => {
          setTimeout(() => {
            setConfirmModalOpen(false);
            setMessage("Email confirmado correctamente");
            setTimeout(() => setMessage(null), 5000);
          }, 2500);
        });

        return;
      }

      setUserData(editData);
      setEditing(null);
      setMessage("Datos actualizados correctamente");
      setTimeout(() => setMessage(null), 2500);
      } catch (error: any) {
      const errMsg = error instanceof Error ? error.message : String(error);
      try { stopConfirm(); } catch { /* ignore errors from stopConfirm */ }
      setConfirmModalOpen(false);
      setMessage(errMsg || "No se pudo actualizar el usuario.");
      setTimeout(() => setMessage(null), 2500);
    }
  };

  if (loading) return <CommonLayout><p>Cargando datos...</p></CommonLayout>;
  if (error) return <CommonLayout><p style={{ color: "red" }}>{error}</p></CommonLayout>;
  if (!userData || !editData) return <CommonLayout><p>No se encontró información del usuario</p></CommonLayout>;

  const hasChanges =
    editData.username !== userData.username ||
    editData.direction !== userData.direction ||
    editData.age !== userData.age ||
    editData.profile_image !== userData.profile_image;

  const pwFieldsFilled = currentPassword || newPasswordInput || newPasswordConfirm;
  const canSave = hasChanges || (showPwForm && pwFieldsFilled);

  const canRemovePhoto = !!editData.profile_image;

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
          <div
            style={{
              display: "flex",
              flexDirection: "column",
              alignItems: "center",
              gap: "0.75rem",
              marginBottom: "1rem",
            }}
          >
            <div style={{
              position: "relative",
              width: 120,
              height: 120,
            }}>
              <img
                src={editData.profile_image || DEFAULT_PROFILE_IMAGE}
                alt="Foto"
                style={{
                  width: "100%",
                  height: "100%",
                  borderRadius: "50%",
                  objectFit: "cover",
                }}
              />
              <input
                id="fileInput"
                type="file"
                accept="image/*"
                style={{ display: "none" }}
                onChange={async (e: React.ChangeEvent<HTMLInputElement>) => {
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
                  right: 4,
                  bottom: 4,
                  padding: 4,
                  borderRadius: "999px",
                  border: "none",
                  backgroundColor: isDarkMode ? "rgba(0,0,0,0.55)" : "rgba(0,0,0,0.12)",
                  cursor: "pointer",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                }}
              >
                {PencilIcon("#f9fafb")}
              </button>
            </div>

            <button
              onClick={() => {
                if (!canRemovePhoto) return;
                setEditData({ ...editData, profile_image: "" });
              }}
              disabled={!canRemovePhoto}
              style={{
                padding: "6px 16px",
                fontSize: "0.9rem",
                borderRadius: "999px",
                border: "1px solid #dc3545",
                backgroundColor: isDarkMode ? "#2b1517" : "#fff5f5",
                color: "#dc3545",
                cursor: canRemovePhoto ? "pointer" : "not-allowed",
                opacity: canRemovePhoto ? 1 : 0.5,
              }}
            >
              Quitar foto
            </button>
          </div>

          <h2 style={{ color: textColor }}>{userData.name} {userData.surname}</h2>

          <div style={{ display: "flex", justifyContent: "center", gap: 8, alignItems: "center" }}>
            {editing === "username" ? (
              <input
                type="email"
                value={editData.username}
                onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEditData({ ...editData, username: e.target.value })}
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
                onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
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
                onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEditData({ ...editData, direction: e.target.value })}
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
            disabled={!canSave}
            style={{
              marginTop: 20,
              padding: "10px 20px",
              backgroundColor: canSave ? "#007bff" : "#6b7280",
              color: "#fff",
              borderRadius: "6px",
              cursor: canSave ? "pointer" : "not-allowed",
              opacity: canSave ? 1 : 0.6,
            }}
          >
            Guardar cambios
          </button>

          <div style={{ marginTop: 8 }}>
            <button
              onClick={() => setShowPwForm((s) => !s)}
              style={{
                padding: "6px 12px",
                backgroundColor: "transparent",
                border: "1px solid #ccc",
                borderRadius: 6,
                cursor: "pointer",
                color: textColor,
              }}
            >
              {showPwForm ? "Ocultar cambio de contraseña" : "Cambiar contraseña"}
            </button>
          </div>

          {message && (
            <p style={{ color: message.includes("correctamente") || message.includes("reenviado") || message.includes("cancelado") ? "green" : "red", marginBottom: 20 }}>
              {message}
            </p>
          )}

          {showPwForm && (
            <div style={{ marginTop: 20, textAlign: "left" }}>
              <h3 style={{ color: textColor }}>Cambiar contraseña</h3>
              <div style={{ display: "flex", flexDirection: "column", gap: 8, maxWidth: 360, margin: "0 auto" }}>
                <input
                  type="password"
                  placeholder="Contraseña actual"
                  value={currentPassword}
                  onChange={(e) => setCurrentPassword(e.target.value)}
                  style={{ padding: 8 }}
                />
                <input
                  type="password"
                  placeholder="Nueva contraseña (mín. 8 caracteres)"
                  value={newPasswordInput}
                  onChange={(e) => setNewPasswordInput(e.target.value)}
                  style={{ padding: 8 }}
                />
                <input
                  type="password"
                  placeholder="Confirmar nueva contraseña"
                  value={newPasswordConfirm}
                  onChange={(e) => setNewPasswordConfirm(e.target.value)}
                  style={{ padding: 8 }}
                />

                {pwError && <p style={{ color: "red" }}>{pwError}</p>}
                {pwSuccess && <p style={{ color: "green" }}>{pwSuccess}</p>}

                <div style={{ display: "flex", justifyContent: "center" }}>
                  <button
                    onClick={async () => {
                      // allow quick single-password change without saving profile
                      setPwError(null);
                      setPwSuccess(null);

                      if (!currentPassword || !newPasswordInput || !newPasswordConfirm) {
                        setPwError("Completá todos los campos");
                        return;
                      }

                      if (newPasswordInput.length < 8) {
                        setPwError("La nueva contraseña debe tener al menos 8 caracteres");
                        return;
                      }

                      if (newPasswordInput !== newPasswordConfirm) {
                        setPwError("La nueva contraseña y su confirmación no coinciden");
                        return;
                      }

                      try {
                        setPwLoading(true);
                        const token = await getAccessToken();
                        await changePassword(token, { currentPassword, newPassword: newPasswordInput, newPasswordConfirm });
                        setPwSuccess("Contraseña actualizada correctamente");
                        setCurrentPassword("");
                        setNewPasswordInput("");
                        setNewPasswordConfirm("");
                        setTimeout(() => setPwSuccess(null), 3000);
                      } catch (err: any) {
                        setPwError(err?.message || "Error al actualizar la contraseña");
                        setTimeout(() => setPwError(null), 4000);
                      } finally {
                        setPwLoading(false);
                      }
                    }}
                    disabled={pwLoading}
                    style={{ padding: "8px 16px", backgroundColor: "#007bff", color: "#fff", border: "none", borderRadius: 6 }}
                  >
                    {pwLoading ? "Guardando..." : "Cambiar contraseña ahora"}
                  </button>
                </div>
              </div>
            </div>
          )}
        
          <ConfirmEmailModal
            open={confirmModalOpen}
            email={userData.pending_username || editData.username}
            status={confirmStatus}
            error={confirmError}
            onCancel={async () => {
              try {
                const token = await getAccessToken();
                await cancelEmailChange(token);

                stopConfirm();
                setConfirmModalOpen(false);
                
                // Restaurar datos visuales al estado original
                if (userData) {
                    setEditData({ ...userData, username: userData.username });
                    setUserData({ ...userData, pending_username: undefined });
                }
                
                setMessage("Cambio de email cancelado");
                setTimeout(() => setMessage(null), 2500);
              } catch (err: any) {
                // Si hay error, igual cerramos para no trabar la UI
                console.error(err);
                stopConfirm();
                setConfirmModalOpen(false);
                setMessage(err?.message || "Error cancelando cambio");
                setTimeout(() => setMessage(null), 2500);
              }
            }}
            onResend={async () => {
              try {
                await resendConfirmation(userData.pending_username || editData.username);
                setMessage("Enlace reenviado");
                setTimeout(() => setMessage(null), 2000);
              } catch (err: any) {
                setMessage(err?.message || "Error reenviando enlace");
                setTimeout(() => setMessage(null), 3000);
              }
            }}
          />
        </div>
      </div>
    </CommonLayout>
  );
}