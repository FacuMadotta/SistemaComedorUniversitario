import { Redirect, Route, Switch } from "wouter";

import { PromotionListScreen } from "@/screens/PromotionListScreen";
import { PromotionEditScreen } from "@/screens/PromotionEditScreen";
import { LoginScreen } from "@/screens/LoginScreen";
import { MainScreen } from "@/screens/MainScreen";
import { SignupScreen } from "@/screens/SignupScreen";
import { VerifyEmailScreen } from "@/screens/VerifyEmailScreen";
import { ForgotPasswordScreen } from "@/screens/ForgotPasswordScreen";
import { ResetPasswordScreen } from "@/screens/ResetPasswordScreen";
import { useToken } from "@/services/TokenContext";
import { useIsAdmin, useIsChef } from "@/services/AuthUtils";
import MenuScreen from "@/screens/MenuScreen";
import IngredientScreen from "@/screens/IngredientScreen";
import CartScreen from "@/screens/OrderScreen";
import OrderHistoryScreen from "@/screens/OrderHistory";
import OrderHistoryReadOnly from "./screens/OrderHistoryUser";
import StatsAdmin from "@/screens/StatsAdmin";
import ProfileScreen from "@/screens/ProfileScreen";
import UserListScreen from "@/screens/UserListScreen";
import NotFoundScreen from "@/screens/NotFoundScreen";

export const Navigation = () => {
  const [tokenState] = useToken();
  const isAdmin = useIsAdmin();
  const isChef = useIsChef();
  
  switch (tokenState.state) {
    case "LOGGED_IN":
    case "REFRESHING":
      return (
        <Switch>
          <Route path="/verify-email">
            <VerifyEmailScreen />
          </Route>
          <Route path="/login">
            <Redirect href="/" />
          </Route>
          <Route path="/promotions">
            {isAdmin ? <PromotionListScreen /> : <Redirect href="/" />}
          </Route>
          <Route path="/promotions/new">
            {isAdmin ? <PromotionEditScreen /> : <Redirect href="/" />}
          </Route>
          <Route path="/promotions/:id">
            {({ id }) => isAdmin ? <PromotionEditScreen id={id} /> : <Redirect href="/" />}
          </Route>
          <Route path="/menu">
            {isChef ? <Redirect href="/" /> : <MenuScreen />}
          </Route>
          <Route path="/stats">
            <StatsAdmin />
            {isAdmin ? <StatsAdmin /> : <Redirect href="/" />}
          </Route>
          <Route path="/ingredients">
            {isAdmin ? <IngredientScreen /> : <Redirect href="/" />}
          </Route>
          <Route path="/cart">
            {isAdmin || isChef ? <Redirect href="/" /> : < CartScreen />}
          </Route>
          <Route path="/orders">
            {isAdmin || isChef ?  < OrderHistoryScreen /> : <Redirect href="/" />}
          </Route>
          <Route path="/myorders">
            {isAdmin || isChef ? <Redirect href="/" /> : < OrderHistoryReadOnly />}
          </Route>
          <Route path="/users">
            {isAdmin ? <UserListScreen /> : <Redirect href="/" />}
          </Route>
          <Route path="/profile">
            <ProfileScreen />
          </Route>
          <Route path="/">
            <MainScreen />
          </Route>
          <Route>
            <NotFoundScreen />
          </Route>
        </Switch>
      );
    case "LOGGED_OUT":
      return (
        <Switch>
          <Route path="/verify-email">
            <VerifyEmailScreen />
          </Route>
          <Route path="/login">
            <LoginScreen />
          </Route>
          <Route path="/signup">
            <SignupScreen />
          </Route>
          <Route path="/forgot-password">
            <ForgotPasswordScreen />
          </Route>
          <Route path="/reset-password">
            <ResetPasswordScreen />
          </Route>
          <Route path="/">
            <Redirect href="/signup" />
          </Route>
          <Route>
            <NotFoundScreen />
          </Route>
        </Switch>
      );
    default:
          // Make the compiler check this is unreachable
      return tokenState satisfies never;
  }
};
