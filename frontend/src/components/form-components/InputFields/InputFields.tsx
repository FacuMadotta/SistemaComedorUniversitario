import { useId } from "react";
import { useState } from "react";

import { ErrorContainer } from "@/components/form-components/ErrorContainer/ErrorContainer";
import { useFieldContext } from "@/config/form-context";

import styles from "./InputFields.module.css";

interface SimpleImageFieldProps {
    label: string;
    value?: string;
    onChange: (base64: string) => void;
}

export const TextField = ({ label }: { label: string }) => {
  return <FieldWithType type="text" label={label} />;
};

export const PasswordField = ({ label }: { label: string }) => {
  return <FieldWithType type="password" label={label} />;
};

export const NumberField = ({ label, min, max }: { label: string; min?: number; max?: number }) => {
    const id = useId();
    const field = useFieldContext<number>();

    return (
        <>
            <label htmlFor={id} className={styles.label}>
                {label}
            </label>
            <div className={styles.dataContainer}>
                <input
                    id={id}
                    name={field.name}
                    type="number"
                    className={styles.input}
                    value={field.state.value}
                    min={min}
                    max={max}
                    onBlur={field.handleBlur}
                    onChange={(e) => field.handleChange(Number(e.target.value))}
                />
                <ErrorContainer errors={field.state.meta.errors} />
            </div>
        </>
    );
};

export const ImageField = ({ label, value = "", onChange }: SimpleImageFieldProps) => {
    const [preview, setPreview] = useState<string>(value);

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];

        if (file) {
            const reader = new FileReader();
            reader.onload = () => {
                const base64 = reader.result as string;
                setPreview(base64);
                onChange(base64);
            };
            reader.readAsDataURL(file);
        } else {
            setPreview("");
            onChange("");
        }
    };
    return (
        <div>
            <label>{label}</label>
            <input
                type="file"
                accept="image/*"
                onChange={handleFileChange}
                style={{ width: "100%", marginBottom: "10px" }}
            />
            {preview && (
                <img
                    src={preview}
                    alt="Preview"
                    style={{
                        maxWidth: "150px",
                        maxHeight: "150px",
                        objectFit: "cover",
                        border: "1px solid #ccc",
                        borderRadius: "4px"
                    }}
                />
            )}
        </div>
    );
};

const FieldWithType = ({ label, type }: { label: string; type: string }) => {
  const id = useId();
  const field = useFieldContext<string>();
  return (
    <>
      <label htmlFor={id} className={styles.label}>
        {label}
      </label>
      <div className={styles.dataContainer}>
        <input
          id={id}
          name={field.name}
          value={field.state.value}
          className={styles.input}
          type={type}
          onBlur={field.handleBlur}
          onChange={(e) => field.handleChange(e.target.value)}
        />
        <ErrorContainer errors={field.state.meta.errors} />
      </div>
    </>
  );
};
