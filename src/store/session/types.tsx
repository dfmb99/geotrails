export interface SessionState {
    isLogged: boolean
    token: string
    user: string
    role: string
}

export interface SessionCookies {
    token: string
    user: string
    role: string
}

export const LOGOUT = "LOGOUT"
export const LOGIN = "LOGIN"

export interface LogoutAction {
    type: typeof LOGOUT
}

export interface LoginAction {
    type: typeof LOGIN
    data: SessionCookies
}

export type SessionActionTypes = LoginAction | LogoutAction