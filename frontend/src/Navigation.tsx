import { Redirect, Route, Switch } from "wouter";

import { BrandCreateScreen } from "@/screens/BrandCreateScreen";
import { BrandDetailScreen } from "@/screens/BrandDetailScreen";
import { BrandListScreen } from "@/screens/BrandListScreen";
import { PromotionListScreen } from "@/screens/PromotionListScreen";
import { PromotionEditScreen } from "@/screens/PromotionEditScreen";
import { LoginScreen } from "@/screens/LoginScreen";
import { MainScreen } from "@/screens/MainScreen";
import { SignupScreen } from "@/screens/SignupScreen";
import { VerifyEmailScreen } from "@/screens/VerifyEmailScreen";
import { ForgotPasswordScreen } from "@/screens/ForgotPasswordScreen";
import { ResetPasswordScreen } from "@/screens/ResetPasswordScreen";
import { useToken } from "@/services/TokenContext";
import MenuScreen from "@/screens/MenuScreen";
import IngredientScreen from "@/screens/IngredientScreen";
import CartScreen from "@/screens/OrderScreen";
import OrderHistoryScreen from "@/screens/OrderHistory";
import OrderHistoryReadOnly from "./screens/OrderHistoryUser";
import StatsAdmin from "@/screens/StatsAdmin";
import ProfileScreen from "@/screens/ProfileScreen";
import UserListScreen from "@/screens/UserListScreen";

export const Navigation = () => {
  const [tokenState] = useToken();
  
  switch (tokenState.state) {
    case "LOGGED_IN":
    case "REFRESHING":
      return (
        <Switch>
          <Route path="/verify-email">
            <VerifyEmailScreen />
          </Route>
          <Route path="/brands">
            <BrandListScreen />
          </Route>
          <Route path="/brands/new">
            <BrandCreateScreen />
          </Route>
          <Route path="/brands/:id">
            {({ id }) => <BrandDetailScreen id={id} />}
          </Route>

          <Route path="/promotions">
            <PromotionListScreen />
          </Route>
          <Route path="/promotions/new">
            <PromotionEditScreen />
          </Route>
          <Route path="/promotions/:id">
            {({ id }) => <PromotionEditScreen id={id} />}
          </Route>

          <Route path="/menu">
            <MenuScreen />
          </Route>
          <Route path="/stats">
            <StatsAdmin />
          </Route>
          <Route path="/ingredients">
            <IngredientScreen />
          </Route>
          <Route path="/cart">
            <CartScreen />
          </Route>
          <Route path="/orders">
            <OrderHistoryScreen />
          </Route>
          <Route path="/myorders">
            <OrderHistoryReadOnly />
          </Route>
          <Route path="/users">
            <UserListScreen />
          </Route>
          <Route path="/profile">
            <ProfileScreen />
          </Route>
          <Route path="/cart">
            <MainScreen />
          </Route>
          <Route path="/">
            <MainScreen />
          </Route>
          <Route>
            <Redirect href="/" />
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
        </Switch>
      );
    default:
          // Make the compiler check this is unreachable
      return tokenState satisfies never;
  }
};
