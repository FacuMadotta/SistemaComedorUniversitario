import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import PromotionForm from "@/components/PromotionManagement/PromotionForm";
import { useLocation } from "wouter";

type Props = {
  id?: string | number;
};

export const PromotionEditScreen = ({ id }: Props) => {
  const [, setLocation] = useLocation();

  return (
    <CommonLayout>
  <PromotionForm id={id} onSaved={() => setLocation('/promotions')} />
    </CommonLayout>
  );
};

export default PromotionEditScreen;
