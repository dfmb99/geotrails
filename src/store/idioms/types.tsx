export const SET_IDIOM = "SET_IDIOM"

interface SetIdiomAction {
    type: typeof SET_IDIOM
    data: Idiom
}

export type SetIdiomType = SetIdiomAction

export interface Idiom {
    idiom: string
    home: {
        tech: string
        team: string
        faqs: string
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
        downloadApp: string
    }
    notFound: string
}