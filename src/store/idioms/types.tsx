export const SET_IDIOM = "SET_IDIOM"

interface SetIdiomAction {
    type: typeof SET_IDIOM
    data: Idiom
}

export type SetIdiomType = SetIdiomAction

export interface Idiom {
    home: {
        tech: string
        team: string
        mobile: string
        android: string
        spring: string
        server: string
        react: string
        web: string
        project: string
        projectDetails: string
        website: string
        androidApp: string
        demo: string
    }
    notFound: string
}