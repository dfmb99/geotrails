import { createStore, combineReducers } from 'redux'
import sessionReducer from "./session/reducers";
import idiomReducer from "./idioms/reducers";
import {CHANGE_PIC, LOGIN, LOGOUT, SessionCookies} from "./session/types";
import {Idiom, SET_IDIOM} from "./idioms/types";
import feedbackReducer from "./feedback/reducers";
import {AutoSnackbarProps} from "../utils/AutoSnackbar";
import {RESET_FEEDBACK, SET_FEEDBACK} from "./feedback/types";

const reducers = combineReducers({
    session: sessionReducer,
    idiom: idiomReducer,
    feedback: feedbackReducer
})

const store = createStore(reducers)

export default store

export const stateToProps = (state: any) => {
    return {
        isLogged: state.session.isLogged,
        token: state.session.token,
        user: state.session.user,
        role: state.session.role,
        idiom: state.idiom,
        feedback: state.feedback,
        profilePic: state.session.profilePic
    }
}

export const dispatchToProps = (dispatch: any) => {
    return {
        logout: () => dispatch({type: LOGOUT}),
        login: (newSession: SessionCookies) => dispatch({type: LOGIN, data: newSession}),
        setIdiom: (newIdiom: Idiom) => dispatch({type: SET_IDIOM, data: newIdiom}),
        setFeedback: (newFeedback: AutoSnackbarProps) => dispatch({type: SET_FEEDBACK, data: newFeedback}),
        resetFeedback: () => dispatch({type: RESET_FEEDBACK}),
        setProfilePic: (newProfilePic : string)=> dispatch({type: CHANGE_PIC, data: newProfilePic})

    }
}

export const feedbackToProps = (dispatch: any) => {
    return {
        setFeedback: (newFeedback: AutoSnackbarProps) => dispatch({type: SET_FEEDBACK, data: newFeedback}),
        resetFeedback: () => dispatch({type: RESET_FEEDBACK})
    }
}

export const idiomToProps = (state: any) => {
    return {
        idiom: state.idiom
    }
}

export type StoreProps = ReturnType<typeof stateToProps> & ReturnType<typeof dispatchToProps>

export type IdiomProps = ReturnType<typeof idiomToProps>

export type IdiomFeedbackProps = ReturnType<typeof idiomToProps> & ReturnType<typeof feedbackToProps>

export type StateProps = ReturnType<typeof stateToProps> & ReturnType<typeof feedbackToProps>