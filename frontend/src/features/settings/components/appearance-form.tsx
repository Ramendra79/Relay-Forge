"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useTheme } from "next-themes";
import { useForm } from "react-hook-form";

import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

import {
  appearanceSchema,
  themeOptions,
  type AppearanceFormValues,
} from "../schemas/appearance-schema";

const labels: Record<AppearanceFormValues["theme"], string> = {
  light: "Light",
  dark: "Dark",
  system: "Match system",
};

/** Reference implementation of the form convention: React Hook Form + Zod schema per feature. */
export function AppearanceForm() {
  const { theme, setTheme } = useTheme();
  const parsedTheme = appearanceSchema.shape.theme.safeParse(theme);

  const {
    register,
    handleSubmit,
    formState: { errors, isDirty },
    reset,
  } = useForm<AppearanceFormValues>({
    resolver: zodResolver(appearanceSchema),
    values: { theme: parsedTheme.success ? parsedTheme.data : "system" },
  });

  const onSubmit = (values: AppearanceFormValues) => {
    setTheme(values.theme);
    reset(values);
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
      <fieldset className="space-y-2">
        <legend className="text-sm font-medium">Theme</legend>
        <div className="flex flex-wrap gap-3">
          {themeOptions.map((option) => (
            <label
              key={option}
              className={cn(
                "flex cursor-pointer items-center gap-2 rounded-md border px-3 py-2 text-sm",
                "has-[:checked]:border-primary has-[:focus-visible]:ring-2 has-[:focus-visible]:ring-ring/50",
              )}
            >
              <input type="radio" value={option} className="accent-primary" {...register("theme")} />
              {labels[option]}
            </label>
          ))}
        </div>
        {errors.theme ? (
          <p role="alert" className="text-sm text-destructive">
            {errors.theme.message}
          </p>
        ) : null}
      </fieldset>
      <Button type="submit" size="sm" disabled={!isDirty}>
        Save preferences
      </Button>
    </form>
  );
}
