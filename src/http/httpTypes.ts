export interface User {
    username: string
    name: string
    email: string
    password: string
    phone?: string
    cellPhone?: string
    city?: string
    country?: string
    address?: string
    dateOfBirth?: string
    photo?: string
    start?: string
    role?: number
    score?:number
}


export interface LoginForm {
    username: string
    password: string
}

export interface RegisterForm {
    username: string
    name: string
    email: string
    password: string
    phone?: string
    cellPhone?: string
    city?: string
    country?: string
    address?: string
    dateOfBirth?: string
    role: number
}


export interface Path {
    id: number
    owner: string
    description?: string
    euclidean: number
    diff: number
    title: string
    topics: string[]
    points: Point[]
    riskZones : Point[]
    photos?: string[]
    messages : Message[]
    rating?: number
    favourite: boolean
    completed?:string[]
    quizId?: number
}


export interface PasswordChanger {
    username: string
    old: string
    pwd: string
}

export interface MailUpdate {
    email: string
    username: string
}

export interface Log {
    key: number
    username: string
    ip: string
    host: string
    loginLatLon: string
    city: string
    country: string
    type: string
    loginInstant: number
}

export interface AllUsersOrder {
    by: string
    value: any
    order: string
}

export interface DatastoreDetails {
    kind: string
    bytes: number
    compositeBytes: number
    compositeIndexes: number
    count: number
    indexBytes: number
    indexes: number
}

export interface Statistics {
    end: number
    premium: number
    backOffice: number
    root: number
    diff0Path: number
    diff1Path: number
    diff2Path: number
    diff3Path: number
}

export interface Message {
    id: number
    path?: number
    group?:number
    text: string
    owner: string
    instant: string
    profilePic: string
    title?: string
}

export interface Point {
    title: string
    text: string
    point: google.maps.LatLng
}

export interface Question{
    id : number
    diff:number
    question :string
    answers : string[]
    right: number
}
export interface Quiz{
    id : number
    name: string
    gen ?: string
    owner ?: string
    questions: number[]
    total?:number
    path ?: number
}
export interface Answer{
    id:number
    quizz: number
    owner: string
    result: Result[]
}

export interface Result{
    given ?:number
    expected:number
}

export interface QuizResult{
    access: string[]
    id: number
    owner: string
    questions: number[]
    quizz: number
    results: Result[]
}

export interface Report {
    id?: number
    owner: string
    type: string
    description: string
    status: number
    screenshots: string[]
    feedback: boolean
    related: number[]
}

export interface NotificationData {
    id: number
    eventTime: number
    type: number
    owner: string
    target: string
    targetName?: string
    params: string[]
}

export interface BadSentiment {
    timestamp: number
    text: string
    type: string
    score: number
}

export interface Sentiments {
    id: number
    owner: string
    occurrences: BadSentiment[]
    decision: string
    cause: string
}

export interface Warning {
    username: string
    cause: string
    decision: string
    banned: boolean
}
export interface Group{
    id : number
    name:string
    owner : string
    users : string[]
    paths : any
    quizzes : any
    titles: string[]
}


export interface GeoPoint{
    id: number
    photos:	string[]
    point: google.maps.LatLng | undefined
    text: string
    title: string
    type: string
}


export interface Corners {
    northeast: google.maps.LatLng
    southwest: google.maps.LatLng
}


