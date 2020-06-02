import {CHANGE_PIC, ChangePicAction, LOGIN, LoginAction, LOGOUT, LogoutAction, SessionCookies} from "./types"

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
export function changePic(newPic: string) : ChangePicAction{
    console.log(newPic)
    return {
        type: CHANGE_PIC,
        data: newPic
    }
}