import {SessionActionTypes, SessionState} from "./types";

const start : SessionState = {
    isLogged: false,
    token: '',
    user: '',
    role: '',
    profilePic : ''
}

export default function sessionReducer(state = start, action: SessionActionTypes) {
    switch(action.type) {
        case "LOGIN":
            state = {
                ...state,
                ...action.data,
                isLogged: true
            }
            break;
        case "LOGOUT":
            state = start
            break;
        case "CHANGE_PIC":
            state={
                ...state,
                profilePic: action.data

            }
            break;
    }
    return state
}