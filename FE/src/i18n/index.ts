import i18n, { type Resource } from "i18next";
import { initReactI18next } from "react-i18next";
import { translations } from "../components/Language/translations";

const resources: Resource = {
  vi: { translation: translations.vi },
  en: { translation: translations.en },
  ko: { translation: translations.ko },
  zh: { translation: translations.zh },
};

const getInitialLanguage = (): string => {
  try {
    const saved = localStorage.getItem("app_language");
    if (saved === "vi" || saved === "en" || saved === "ko" || saved === "zh") {
      return saved;
    }
  } catch {
    // ignore localStorage errors
  }
  return "vi";
};

i18n.use(initReactI18next).init({
  resources,
  lng: getInitialLanguage(),
  fallbackLng: "vi",
  supportedLngs: ["vi", "en", "ko", "zh"],
  interpolation: {
    escapeValue: false,
  },
  react: {
    useSuspense: false,
  },
  debug: import.meta.env.DEV,
  load: "languageOnly",
  ns: ["translation"],
  defaultNS: "translation",
});

export default i18n;
