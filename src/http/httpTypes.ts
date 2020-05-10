

export interface User {
    username: string
    name: string
    email: string
    password: string
    phone?: string
    cellPhone?: string
    city?: string
    district?: string
    address?: string
    dateOfBirth?: string
    photo?: string
    start?: string
    role?: number
}


export interface LoginForm{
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
    district?: string
    address?: string
    dateOfBirth?: string
    role: number
}

export interface LatLng{
    lat : number
    lng : number
}
export interface Path{
    id?:number
    owner: string
    description?: string
    euclidean?: number
    diff?: number
    title:string
    topics:string[]
    points:LatLng[]
}
export interface PathForm {
    title: string
    desc: string
}

export interface PasswordChanger {
    username: string
    old: string
    pwd: string
}

export interface ProfileForm {
    username: string
    email: string
    name: string
    phone?: string
    cellPhone?: string
    city?: string
    district?: string
    address?: string
    dateOfBirth?: string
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
