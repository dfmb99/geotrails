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
    start?: string
    role?: number
}

export interface Credentials {
    username: string
    password: string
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
}

export interface PasswordChanger {
    old: string
    newPwd: string
}

export interface ProfileForm {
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
    pic: string
}
