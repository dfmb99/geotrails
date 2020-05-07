// Based on https://gist.github.com/leewinder/a1f6bc5100fc2573b47bb2e0b7937f34

export enum PasswordStrength {
    Common,
    Short,
    Unsafe,
    Weak,
    Ok,
    Moderate,
    Strong,
    VStrong
}

export class PasswordChecker {

    private commonPatterns = /passw.*|12345.*|09876.*|qwert.*|asdfg.*|zxcvb.*/
    private uppercaseRegex = /.*[A-Z].*/
    private lowercaseRegex = /.*[a-z].*/
    private numberRegex = /.*[0-9].*/
    private specialRegex = /[^a-zA-Z0-9]/
    excludes: string[]
    minLength: number

    constructor(minLength: number, excludes?: string[]) {
        this.minLength = minLength
        this.excludes = excludes === undefined ? [] : excludes
    }

    addExclude(exclude: string) {
        this.excludes.push(exclude)
    }

    flushAddExclude(exclude: string) {
        this.excludes = []
        this.addExclude(exclude)
    }

    rmvExclude(exclude: string) {
        const i = this.excludes.indexOf(exclude)
        if (i !== -1)
            this.excludes.splice(i, 1)
    }

    setMinLength(minLength: number) {
        this.minLength = minLength
    }

    isCommon(pwd: string): boolean {
        return this.commonPatterns.test(pwd) || pwd in this.excludes
    }

    hasLetters(pwd: string): boolean {
        return this.hasUppercase(pwd) || this.hasLowercase(pwd)
    }

    hasUppercase(pwd: string): boolean {
        return this.uppercaseRegex.test(pwd)
    }

    hasLowercase(pwd: string): boolean {
        return this.lowercaseRegex.test(pwd)
    }

    hasNumbers(pwd: string): boolean {
        return this.numberRegex.test(pwd)
    }

    hasSpecial(pwd: string): boolean {
        return this.specialRegex.test(pwd)
    }

    evaluate(pwd: string): PasswordStrength {
        let value = 0
        value += Math.floor(pwd.length / this.minLength)
        if (value === 0 )
            return PasswordStrength.Short
        if(!(this.hasUppercase(pwd) && this.hasNumbers(pwd)))
            return PasswordStrength.Unsafe
        value += this.booleanToInt(this.hasLowercase(pwd)) +
            this.booleanToInt(this.hasUppercase(pwd))*2 +
            this.booleanToInt(this.hasNumbers(pwd)) +
            this.booleanToInt(this.hasSpecial(pwd))*2
        if(this.isCommon(pwd))
            return PasswordStrength.Common
        switch(value) {
            case 2: return PasswordStrength.Unsafe
            case 3: return PasswordStrength.Weak
            case 4: return PasswordStrength.Ok
            case 5: return PasswordStrength.Moderate
            case 6: return PasswordStrength.Strong
            default: return PasswordStrength.VStrong
        }
    }

    private booleanToInt(bool: boolean): number {
        return bool ? 1 : 0
    }
}
