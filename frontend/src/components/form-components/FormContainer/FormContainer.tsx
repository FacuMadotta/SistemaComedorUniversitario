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
      <div className={styles.errorSection}>
        {extraError ? <ErrorContainer errors={[extraError]} /> : <div className={styles.errorPlaceholder}></div>}
      </div>
      {showSubmitButton && <SubmitButton />}
    </form>
  );
};
