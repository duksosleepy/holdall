import {showNotification} from "@vaadin/flow-frontend/a-notification";

export class AppNotification {
    public static showError(message: string, duration: number = 2000) {
        AppNotification.show(message, 'top-center', 'error', duration);
    }

    public static showSuccess(message: string, duration: number = 2000) {
        AppNotification.show(message, 'top-center', 'success', duration);
    }

    public static show(message: string, position: string, theme: string, duration: number) {
        showNotification(message, {
            position: position,
            theme: theme,
            duration: duration,
        });
    }
}
