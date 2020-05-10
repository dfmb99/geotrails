export const SET_IDIOM = "SET_IDIOM"

interface SetIdiomAction {
    type: typeof SET_IDIOM
    data: Idiom
}

export type SetIdiomType = SetIdiomAction

export interface Idiom {
    footer:string
    idiom: string
    docs: {
        title: string
        endpoints: string
        types: string
    },
    endpoints: {
        users: string
        system: string
        select: string
        ret: string
        parameters: string
        needed: string
        required: string
        optional: string
        defValue: string
        errors: string
        desc: string
        comments: string
        paths:string
        riskZones: string
    },
    types: {
        name: string
        required: string
        optional: string
    },
    login:{
        title: string
        user: string
        password : string
        login : string
        insert : string
    },
    paths:{
        title:string
        desc : string
    }

}
