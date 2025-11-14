import React, { useEffect } from "react";
import { Link, useLocation } from "wouter";

import { ErrorBoundary } from "@/components/ErrorBoundary/ErrorBoundary";
import { useToken } from "@/services/TokenContext";
import { useIsAdmin, useIsChef } from "@/services/AuthUtils";

import styles from "./CommonLayout.module.css";

export const CommonLayout = ({ children }: React.PropsWithChildren) => {
  const [tokenState] = useToken();
  const [, setLocation] = useLocation();

  useEffect(() => {
    if (tokenState.state === "LOGGED_OUT") {
      setLocation("/signup"); 
    }
  }, [tokenState]);

  return (
    <div className={styles.mainLayout}>
      <ul className={styles.topBar}>{tokenState.state === "LOGGED_OUT" ? <LoggedOutLinks /> : <LoggedInLinks />}</ul>
      <div className={styles.body}>
        <ErrorBoundary>{children}</ErrorBoundary>
      </div>
    </div>
  );
};

const LoggedOutLinks = () => {
  return (
    <>
      <li>
        <Link href="/login">Log in</Link>
      </li>
      <li>
        <Link href="/signup">Sign Up</Link>
      </li>
    </>
  );
};

const LoggedInLinks = () => {
  const [, setTokenState] = useToken();
  const isAdmin = useIsAdmin();
  const isChef = useIsChef();
  const [, setLocation] = useLocation();

  const logOut = () => {
    setTokenState({ state: "LOGGED_OUT" });
    setLocation("/signup");
  };

  return (
    <>
      <li>
        <Link href="/under-construction">Main Page</Link>
      </li>
      {isChef ? <></> : <li>
        <Link href="/menu">Menús</Link>
      </li>}
      {isAdmin ? <li>
        <Link href="/ingredients">Ingredientes</Link>
      </li> : <></>}
      {isAdmin ? <li>
        <Link href="/stats">Estadísticas</Link>
      </li> : <></>}
      {(isAdmin || isChef) ? <></> : <li>
        <Link href="/myorders">Historial</Link>
      </li> }
      {(isAdmin || isChef) ? <li>
        <Link href="/orders">Ordenes</Link>
      </li> : <></> }
      {isAdmin ? <li>
        <Link href="/promotions">Promociones</Link>
      </li> : <></>}
      {isAdmin ? <li>
        <Link href="/users">Usuarios</Link>
      </li> : <></>}
      <li>
        <Link href="/profile">Mi Perfil</Link>
      </li>
      <li>
        <button onClick={logOut}>Log out</button>
      </li>
    </>
  );
};
