import "i18next";
import { translations } from "../components/Language/translations";

type TranslationKeys = typeof translations.vi;

declare module "i18next" {
  interface CustomTypeOptions {
    defaultNS: "translation";
    resources: {
      translation: TranslationKeys;
    };
  }
}
