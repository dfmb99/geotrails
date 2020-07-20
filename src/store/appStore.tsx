import { createStore , combineReducers} from 'redux'
import idiomReducer from "./idioms/reducers";
import {Idiom, SET_IDIOM} from "./idioms/types";

const store = combineReducers({
    idiom: idiomReducer
})

export default createStore(store)

export const idiomToProps = (state: any) => {
    return {
        idiom: state.idiom
    }
}

export const dispatchToProps = (dispatch: any) => {
    return {
        setIdiom: (newIdiom: Idiom) => dispatch({type: SET_IDIOM, data: newIdiom})
    }
}

export type IdiomProps = ReturnType<typeof idiomToProps>

export type StoreProps = ReturnType<typeof idiomToProps> & ReturnType<typeof dispatchToProps>