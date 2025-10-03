import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useAppForm } from "@/config/use-app-form";
import { SignupRequestSchema } from "@/models/Login";
import { useSignup } from "@/services/UserServices";
import {ImageField, NumberField} from "@/components/form-components/InputFields/InputFields";

export const SignupScreen = () => {
  const { mutate, error } = useSignup();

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
    },
    validators: {
      onChange: SignupRequestSchema,
    },
    onSubmit: async ({ value }) => mutate(value),
  });

  return (
    <CommonLayout>
      <h1>Sign Up</h1>
      <formData.AppForm>
        <formData.FormContainer extraError={error}>
          <formData.AppField name="username" children={(field) => <field.TextField label="Username" />} />
          <formData.AppField name="password" children={(field) => <field.PasswordField label="Password" />} />
            <formData.AppField name="name" children={(field) => <field.TextField label="Name" />} />
            <formData.AppField name="surname" children={(field) => <field.TextField label="Surname" />} />
            <formData.AppField name="age" children={() => <NumberField label="Age" />} />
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
              <label>
                <input
                  type="checkbox"
                  checked={field.state.value === "ROLE_ADMIN"}
                  onChange={() => field.handleChange(field.state.value === "ROLE_ADMIN" ? "ROLE_USER" : "ROLE_ADMIN")}
                />
                Admin
              </label>
            )}
          />
        </formData.FormContainer>
      </formData.AppForm>
    </CommonLayout>
  );
};
