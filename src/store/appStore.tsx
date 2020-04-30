import { createStore, combineReducers } from 'redux'
import sessionReducer from "./session/reducers";
import idiomReducer from "./idioms/reducers";
import {LOGIN, LOGOUT, SessionCookies} from "./session/types";
import {Idiom, SET_IDIOM} from "./idioms/types";

const reducers = combineReducers({
    session: sessionReducer,
    idiom: idiomReducer
})

const store = createStore(reducers)

export default store

export const stateToProps = (state: any) => {
    return {
        isLogged: state.session.isLogged,
        token: state.session.token,
        user: state.session.user,
        role: state.session.role,
        idiom: state.idiom
    }
}

export const dispatchToProps = (dispatch: any) => {
    return {
        logout: () => dispatch({type: LOGOUT}),
        login: (newSession: SessionCookies) => dispatch({type: LOGIN, data: newSession}),
        setIdiom: (newIdiom: Idiom) => dispatch({type: SET_IDIOM, data: newIdiom})
    }
}

export const idiomToProps = (state: any) => {
    return {
        idiom: state.idiom
    }
}

export type StoreProps = ReturnType<typeof stateToProps> & ReturnType<typeof dispatchToProps>

export type IdiomProps = ReturnType<typeof idiomToProps>

export type StateProps = ReturnType<typeof stateToProps>