import {SET_IDIOM, Idiom, SetIdiomType} from "./types"

export function setIdiom(newIdiom: Idiom) : SetIdiomType {
    return {
        type: SET_IDIOM,
        data: newIdiom
    }
}