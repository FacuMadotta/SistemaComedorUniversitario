import React from "react";

import { ErrorContainer } from "@/components/form-components/ErrorContainer/ErrorContainer";
import { SubmitButton } from "@/components/form-components/SubmitButton/SubmitButton";
import { useFormContext } from "@/config/form-context";

import styles from "./FormContainer.module.css";

export const FormContainer = ({ extraError, children, showSubmitButton = true }: React.PropsWithChildren<{ extraError: Error | null, showSubmitButton?: boolean }>) => {
  const form = useFormContext();

  return (
    <form
      className={styles.form}
      onSubmit={(e) => {
        e.stopPropagation();
        e.preventDefault();
        form.handleSubmit();
      }}
    >
      {children}
      {extraError && <ErrorContainer errors={[extraError]} />}
      {showSubmitButton && <SubmitButton />}
    </form>
  );
};
