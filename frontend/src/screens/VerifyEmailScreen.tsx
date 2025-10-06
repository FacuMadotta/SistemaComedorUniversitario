import { useEffect, useState } from "react";
import { useLocation } from "wouter";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { BASE_API_URL } from "@/config/app-query-client";

export const VerifyEmailScreen = () => {
    const [status, setStatus] = useState<"loading" | "success" | "error">("loading");
    const [message, setMessage] = useState<string>("");
    const [, navigate] = useLocation();

    useEffect(() => {
        const token = new URLSearchParams(window.location.search).get("token");

        if (!token) {
            setStatus("error");
            setMessage("Token no proporcionado.");
            return;
        }

        const verifyEmail = async () => {
            try {
                const apiUrl = `${BASE_API_URL}/users/verification?token=${token}`;
                const response = await fetch(apiUrl, {
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json",
                    },
                });

                const data = await response.json();

                if (response.ok) {
                    setStatus("success");
                    setMessage(data.message || "Tu cuenta fue verificada correctamente.");
                    // Redirigir al login después de 3 segundos
                    setTimeout(() => {
                        navigate("/login");
                    }, 3000);
                } else {
                    setStatus("error");
                    setMessage(data.message || "Error al verificar la cuenta.");
                }
            } catch (error) {
                console.error("Error verificando email:", error);
                setStatus("error");
                setMessage("Error de conexión con el servidor.");
            }
        };

        verifyEmail();
    }, [navigate]);

    return (
        <CommonLayout>
            <div className="flex flex-col items-center justify-center min-h-[60vh] text-center space-y-4">
                {status === "loading" && (
                    <>
                        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-gray-900"></div>
                        <p className="text-gray-500 text-lg">Verificando tu cuenta...</p>
                    </>
                )}

                {status === "success" && (
                    <>
                        <div className="text-green-600 text-6xl">✅</div>
                        <p className="text-green-600 text-lg font-semibold">{message}</p>
                        <p className="text-gray-500">Serás redirigido al login en unos segundos...</p>
                        <button
                            onClick={() => navigate("/login")}
                            className="bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700"
                        >
                            Ir al Login
                        </button>
                    </>
                )}

                {status === "error" && (
                    <>
                        <div className="text-red-600 text-6xl">❌</div>
                        <p className="text-red-600 text-lg font-semibold">{message}</p>
                        <div className="space-x-4">
                            <button
                                onClick={() => navigate("/signup")}
                                className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
                            >
                                Registrarse
                            </button>
                            <button
                                onClick={() => navigate("/login")}
                                className="bg-gray-600 text-white px-4 py-2 rounded hover:bg-gray-700"
                            >
                                Iniciar Sesión
                            </button>
                        </div>
                    </>
                )}
            </div>
        </CommonLayout>
    );
};