import { z } from "zod";

export const themeOptions = ["light", "dark", "system"] as const;

export const appearanceSchema = z.object({
  theme: z.enum(themeOptions),
});

export type AppearanceFormValues = z.infer<typeof appearanceSchema>;
