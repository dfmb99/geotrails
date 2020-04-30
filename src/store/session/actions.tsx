import {LOGIN, LoginAction, LOGOUT, LogoutAction, SessionCookies} from "./types"

export function login(newSession: SessionCookies) : LoginAction {
    return {
        type: LOGIN,
        data: newSession
    }
}

export function  logout() : LogoutAction {
    return {
        type: LOGOUT
    }

}