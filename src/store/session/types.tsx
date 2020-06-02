export interface SessionState {
    isLogged: boolean
    token: string
    user: string
    role: string
    profilePic : string
}

export interface SessionCookies {
    token: string
    user: string
    role: string
    profilePic: string

}

export const LOGOUT = "LOGOUT"
export const LOGIN = "LOGIN"
export const CHANGE_PIC = "CHANGE_PIC"

export interface LogoutAction {
    type: typeof LOGOUT
}

export interface LoginAction {
    type: typeof LOGIN
    data: SessionCookies
}
export interface ChangePicAction{
    type : typeof CHANGE_PIC
    data: string
}

export type SessionActionTypes = LoginAction | LogoutAction | ChangePicAction