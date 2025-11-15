import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useAppForm } from "@/config/use-app-form";
import { SignupRequestSchema } from "@/models/Login";
import { useSignup } from "@/services/UserServices";
import {ImageField} from "@/components/form-components/InputFields/InputFields";
import { ErrorContainer } from "@/components/form-components/ErrorContainer/ErrorContainer";
import { useState } from "react";

import styles from "../styles/SignupScreen.module.css";
import inputStyles from "@/components/form-components/InputFields/InputFields.module.css";

export const SignupScreen = () => {
  const [isAdmin, setIsAdmin] = useState(false);
  const { mutate, error, isSuccess, data } = useSignup();

  const formData = useAppForm({
    defaultValues: {
        username: "",
        password: "",
        name:"",
        surname:"",
        age:0,
        direction:"",
        role: "ROLE_USER",
        profile_image:"",
        adminPassword: "",
    },
    validators: {
      onChange: SignupRequestSchema,
    },
    onSubmit: async ({ value }) => mutate(value),
  });

  // Mostrar mensaje de éxito si el registro fue exitoso
  if (isSuccess && data) {
    return (
      <CommonLayout>
        <div className={styles.successContainer}>
          <h1>Registro Exitoso</h1>
          <p>{(data as any)?.message || "Usuario creado exitosamente. Revisa tu email para confirmar la cuenta."}</p>
          <p>
            <a href="/login">Ir al Login</a>
          </p>
        </div>
      </CommonLayout>
    );
  }

  return (
    <CommonLayout>
      <div className={styles.signupContainer}>
        <h1>Sign Up</h1>
        <formData.AppForm>
          <formData.FormContainer extraError={error}>
            <formData.AppField name="username" children={(field) => <field.TextField label="Username" />} />
            <formData.AppField name="password" children={(field) => <field.PasswordField label="Password" />} />
              <formData.AppField name="name" children={(field) => <field.TextField label="Name" />} />
              <formData.AppField name="surname" children={(field) => <field.TextField label="Surname" />} />
              <formData.AppField name="age" children={(field) => (
                  <div style={{ gridColumn: 'span 2', display: 'grid', gridTemplateColumns: '200px 1fr', alignItems: 'stretch', gap: '1rem' }}>
                    <label htmlFor="age" className={inputStyles.label}>Age</label>
                    <div className={inputStyles.dataContainer}>
                      <input
                        id="age"
                        name="age"
                        type="number"
                        className={inputStyles.input}
                        value={field.state.value || ""}
                        min="1"
                        max="120"
                        onChange={(e) => field.handleChange(Number(e.target.value) || 0)}
                        onBlur={field.handleBlur}
                      />
                      <ErrorContainer
                        errors={field.state.meta.errors.map((err: any) => ({
                          message: err ? (typeof err === "string" ? err : String((err as any).message ?? err)) : "Invalid age",
                        }))}
                      />
                    </div>
                  </div>
              )} />
              <formData.AppField name="direction" children={(field) => <field.TextField label="Direction" />} />
              <formData.AppField
                  name="profile_image"
                  children={(field) => (
                      <ImageField
                          label="ProfileImage"
                          value={field.state.value}
                          onChange={field.handleChange}
                      />
                  )}
              />
            <formData.AppField
              name="role"
              children={(field) => (
                <>
                  <label>
                    <input
                      type="checkbox"
                      checked={field.state.value === "ROLE_ADMIN"}
                      onChange={() => {
                        const newRole = field.state.value === "ROLE_ADMIN" ? "ROLE_USER" : "ROLE_ADMIN";
                        field.handleChange(newRole);
                        setIsAdmin(newRole === "ROLE_ADMIN");
                      }}
                    />
                    Admin
                  </label>
                </>
              )}
            />
            {isAdmin && (
              <formData.AppField
                name="adminPassword"
                children={(field) => <field.PasswordField label="Admin Password" />}
              />
            )}
          </formData.FormContainer>
        </formData.AppForm>
      </div>
    </CommonLayout>
  );
};
