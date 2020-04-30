import {Idiom, SET_IDIOM, SetIdiomType} from "./types"

const start : Idiom = require('./../../services/idioms/pt.json')

export default function idiomReducer(state = start, action: SetIdiomType) : Idiom {
    if (action.type === SET_IDIOM) {
        state = {
            ...state,
            ...action.data
        }
    }
    return state
}
