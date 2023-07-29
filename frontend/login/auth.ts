import {LoginResult, logout as logoutImpl} from '@hilla/frontend';
import AppUser from 'Frontend/generated/com/xor/groundwork/domain/model/user/AppUser';
import {getCurrentUserInfo} from 'Frontend/generated/UserInfoEndpoint';
import {appStore} from 'Frontend/stores/app-store';
import {loginCustom} from "Frontend/login/helpers/authImplCustom";
import {UserInfoEndpoint} from "Frontend/generated/endpoints";

interface Authentication {
  user: AppUser;
  timestamp: number;
}

let authentication: Authentication | undefined = undefined;

const AUTHENTICATION_KEY = 'authentication';
const THIRTY_DAYS_MS = 30 * 24 * 60 * 60 * 1000;

const storedAuthenticationJson = localStorage.getItem(AUTHENTICATION_KEY);

if (storedAuthenticationJson !== null) {
  const storedAuthentication = JSON.parse(storedAuthenticationJson) as Authentication;
  // Check that the stored timestamp is not older than 30 days
  const hasRecentAuthenticationTimestamp = new Date().getTime() - storedAuthentication.timestamp < THIRTY_DAYS_MS;
  if (hasRecentAuthenticationTimestamp) {
    // Use loaded authentication
    authentication = storedAuthentication;
  } else {
    // Delete expired stored authentication
    setSessionExpired();
  }
}

/**
 * Forces the session to expire and removes user information stored in
 * `localStorage`.
 */
export function setSessionExpired() {
  authentication = undefined;
  // Delete the authentication from the local storage
  localStorage.removeItem(AUTHENTICATION_KEY);
}

/**
 * Login wrapper method that retrieves user information.
 *
 * Uses `localStorage` for offline support.
 */
export async function login(username: string, password: string): Promise<LoginResult> {
  const result = await loginCustom(username, password);
  if (!result.error) {
    // Get user info from endpoint
    const user = await UserInfoEndpoint.getCurrentUserInfo();
    if (user) {
      authentication = {
        user,
        timestamp: new Date().getTime(),
      };
      localStorage.setItem(AUTHENTICATION_KEY, JSON.stringify(authentication));
    } else {
      let res: LoginResult = {
        error: true,
        errorTitle: 'Unknown error occurred, please try again after some time'
      }
    }
  }

  return result;
}

/**
 * Login wrapper method that retrieves user information.
 *
 * Uses `localStorage` for offline support.
 */
export async function logout() {
  setSessionExpired();
  appStore.customerLoggedOut();
  return await logoutImpl();
}

/**
 * Checks if the user is logged in.
 */
export function isLoggedIn() {
  return !!authentication;
}

/**
 * Checks if the user has the role.
 */
export function isUserInRole(role: string) {
  if (!authentication) {
    return false;
  }

  var result: boolean = false;
  if (authentication.user.role && authentication.user.role.length > 0) {
    authentication.user.role.map((userRole) => {
      if (role === userRole?.role) {
        result = true;
      }
    });
  }

  return result;
}
