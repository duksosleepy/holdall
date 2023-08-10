import {makeAutoObservable, runInAction} from 'mobx';
import {registerTranslateConfig, use} from 'lit-translate';

export class LanguageStore {
    public static LANG_EN = "en";
    public static LANG_VN = "vn";

    selectedLanguage: "en" | "vn" = "en";

    constructor() {
        makeAutoObservable(this);
    }

    public async initTranslation() {
        registerTranslateConfig({
            loader: lang => {
                import(`./translations/${lang}.json`).then(value => console.warn(value.default));
                return import(`./translations/${lang}.json`);
            }
        });

        this.changeLocale("vn");
    }

    changeLocale(lang: "en" | "vn") {
        this.selectedLanguage = lang;
        use(lang);
    }
}

export const languageStore = new LanguageStore();