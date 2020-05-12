export const SET_IDIOM = "SET_IDIOM"

interface SetIdiomAction {
    type: typeof SET_IDIOM
    data: Idiom
}

export type SetIdiomType = SetIdiomAction

export interface Idiom {
    footer:string
    idiom: string
    confirm: string
    admin: {
        welcome: string
        genStats: string
        documentation: string
    }
    changepwd: {
        confirm: string
        confirmation: string
        password: string
        success: string
        text: string
        already: string
    }
    header: {
        title: string,
        login: string,
        register: string
        loggedIn: string
        exists: string
        notExists: string
        notFilled: string
        wrongPassword: string
        mailSent: string
        user: string
    },
    register: {
        title: string
        newAccount: string
        username: string
        email: string
        name: string
        password: string
        confirmation: string
        phone: string
        cellphone: string
        city: string
        district: string
        address: string
        dateOfBirth: string
        needed: string
        invalidMail : string
        weakPass : string
        strongPass: string
        wrongConfirmation: string
        invalidBirth : string
        weak: string
        ok: string
        strong: string
        veryStrong: string
    }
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
        username: string
        user: string
        password : string
        login : string
        insert : string
    },
    paths:{
        search: string
        doSearch: string
        create: string
        welcome: string
        title: string
        description: string
    },
    path: {
        title: string
        desc: string
        titleBar: string
        descBar: string
        submit: string
        newPath: string
        listUserPaths: string
        listPaths: string
        delete: string
        deleted: string
        cancel: string
        changePic: string
        choosePic: string
        logout: string
        maxed: string
        text: string
        example: string
    }
    forgot: string
    sidenav: {
        home: string,
        profile : string,
        backoffice : string,
        paths : string
        admin: string
    },
    profile: {
        username: string
        email: string
        name: string
        password: string
        confirmation: string
        oldPass: string
        phone: string
        cellphone: string
        city: string
        district: string
        address: string
        dateOfBirth: string
        login: string
        changePass: string
        save: string
        retHome: string
        delete: string
        deleted: string
        edited: string
    },
    passEval: string[]

}
