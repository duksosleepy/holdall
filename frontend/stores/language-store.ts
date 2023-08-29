import {makeAutoObservable} from 'mobx';
import {registerTranslateConfig, use} from 'lit-translate';

export class LanguageStore {
    public static LANG_EN = "en";
    public static LANG_VN = "vn";
    public static LOCAL_STORAGE_LANG_KEY = "userLang";
    public static DEFAULT_LANG: "vn" | "en" = "vn";

    selectedLanguage: "en" | "vn" = "en";

    constructor() {
        makeAutoObservable(this);
        this.changeUserSelectedLangFromStore();
    }

    private changeUserSelectedLangFromStore() {
        let fromLocalStore = localStorage.getItem(LanguageStore.LOCAL_STORAGE_LANG_KEY);
        if (fromLocalStore && ( fromLocalStore === 'vn' || fromLocalStore == 'en')) {
            this.changeLocale(fromLocalStore);
        } else {
            this.changeLocale(LanguageStore.DEFAULT_LANG);
        }
    }

    public async initTranslation() {
        registerTranslateConfig({
            loader: lang => {
                return import(`./translations/${lang}.json`);
            }
        });

        this.changeUserSelectedLangFromStore();
    }

    changeLocale(lang: "en" | "vn") {
        this.selectedLanguage = lang;
        localStorage.setItem(LanguageStore.LOCAL_STORAGE_LANG_KEY, this.selectedLanguage);
        use(lang).then();
    }
}

export const languageStore = new LanguageStore();