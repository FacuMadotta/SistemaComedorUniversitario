import React from "react";

interface Props {
  open: boolean;
  email: string;
  status: "idle" | "pending" | "confirmed" | "error" | "cancelled";
  error?: string | null;
  onCancel: () => void;
  onResend: () => void;
}

export const ConfirmEmailModal: React.FC<Props> = ({ open, email, status, error, onCancel, onResend }) => {
  if (!open) return null;

  const isPending = status === "pending";
  const isConfirmed = status === "confirmed";

  return (
    <div style={{ position: "fixed", inset: 0, display: "flex", alignItems: "center", justifyContent: "center", backgroundColor: "rgba(0,0,0,0.5)", zIndex: 9999 }}>
      <div style={{ width: 420, maxWidth: "92%", borderRadius: 12, padding: 20, background: "var(--bg-card, #111)", color: "var(--text, #f0f0f0)", textAlign: "center" }}>
        <div style={{ fontSize: 36, marginBottom: 8 }}>{isConfirmed ? "✅" : "✉️"}</div>
        <h3 style={{ margin: 0 }}>{isConfirmed ? "¡Confirmado con éxito!" : "Confirma tu email"}</h3>
        <p style={{ color: "#9ca3af" }}>
          {isConfirmed ? `El email ${email} fue verificado.` : `Te enviamos un enlace a ${email}. Por favor revisá tu bandeja y hacé clic en el enlace.`}
        </p>

        {isPending && (
          <div style={{ display: "flex", alignItems: "center", justifyContent: "center", gap: 8, marginTop: 8 }}>
            <div className="animate-spin" style={{ border: "4px solid rgba(255,255,255,0.1)", borderTopColor: "#fff", borderRadius: "999px", width: 28, height: 28 }}></div>
            <span>Esperando confirmación...</span>
          </div>
        )}

        {status === "error" && (
          <p style={{ color: "#f87171" }}>{error || "Ocurrió un error al verificar el email."}</p>
        )}

        {!isConfirmed && (
          <div style={{ display: "flex", justifyContent: "center", gap: 12, marginTop: 16 }}>
            <button onClick={onCancel} style={{ padding: "8px 12px", borderRadius: 8, background: "transparent", color: "#cbd5e1", border: "1px solid rgba(255,255,255,0.06)" }}>
              Cancelar
            </button>
            <button onClick={onResend} style={{ padding: "8px 12px", borderRadius: 8, background: "#0ea5a2", color: "white", border: "none" }}>
              Reenviar enlace
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

export default ConfirmEmailModal;
