import React, {FC} from 'react';
import {Button, TextField} from "@material-ui/core";
import './Register.css'
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";

interface IProps extends IdiomProps {

}

const Register: FC<IProps> = (props) => {

    const USERNAME = "username"
    const NAME = "name"
    const EMAIL = "email"
    const PASSWORD = "password"
    const PASSWORD_CHECK = "confirmation"
    const CITY = "city"
    const DISTRICT = "district"
    const ADDRESS = "address"
    const PHONE = "phone"
    const CELLPHONE = "cellphone"
    const DATEOFBIRTH = "dateOfBirth"
/*
    const checkValidity = (event: any) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch (id) {
            case NAME:
                if (value !== '') {
                    setHasChanged({...hasChanged, username: true})
                    if (value.length < 8)
                        setErrors({...errors, username: props.idiom.register.usernameTooShort})
                    else {
                        setValidForm({...validForm, username: value})
                        setErrors({...errors, username: ' '})
                    }
                } else {
                    if (hasChanged.username) {
                        setErrors({...errors, username: props.idiom.register.needed})
                        setValidForm({...validForm, username: ''})
                    }
                }
                break
            case EMAIL:
                if(value !== '') {
                    setHasChanged({...hasChanged, email: true})
                    if(!value.includes('@') || !value.includes('.'))
                        setErrors({...errors, email: props.idiom.register.malformedEmail})
                    else {
                        setValidForm({...validForm, email: value})
                        setErrors({...errors, email: ' '})
                    }
                } else {
                    if(hasChanged.email) {
                        setErrors({...errors, email: props.idiom.register.needed})
                        setValidForm({...validForm, email: ''})
                    }
                }
                break
            case PASSWORD:
                if (value !== '') {
                    let pwd = event.target.value as string
                    let res = checker.evaluate(pwd).valueOf()
                    setErrors({...errors, password: props.idiom.passEval[res]})
                    if (res > 4) {
                        setValidForm({...validForm, password: pwd})
                    } else
                        setValidForm({...validForm, password: ''})
                }
                break
            case PASSWORD_CHECK:
                if (value !== '') {
                    if (value !== validForm.password && validForm.password !== '')
                        setErrors({...errors, passwordCheck: props.idiom.register.passwordUnmatched})
                    else
                        setErrors({...errors, passwordCheck: ' '})
                }
                break
            case CITY:
                setValidForm({...validForm, city: value})
                break
            case DISTRICT:
                setValidForm({...validForm, district: value})
                break
            case ADDRESS:
                setValidForm({...validForm, address: value})
                break
            case PHONE:
                setValidForm({...validForm, phone: value})
                break
            case CELLPHONE:
                setValidForm({...validForm, cellPhone: value})
                break
        }
        if(errors.email === ' ' && errors.password === ' ' && errors.username === ' ' && errors.passwordCheck === ' ')
            setSubmitActive(true)
        console.log(validForm)
    }

*/
  return (
        <div className="register-wrapper"> {props.idiom.register.title}
            <div className="register-input">
            <TextField id={USERNAME} type="text" label={"* " + props.idiom.register.username}></TextField><p></p>
            <TextField id={EMAIL} type="text" label={"* " + props.idiom.register.email}></TextField><p></p>
            <TextField id={NAME} type="text" label={"* " + props.idiom.register.name} ></TextField><p></p>
            <TextField id={PASSWORD} type="password" label={"* " + props.idiom.register.password} ></TextField><p></p>
            <TextField id={PASSWORD_CHECK} type="password" label={"* " + props.idiom.register.confirmation} ></TextField><p></p>
             <TextField id={PHONE} type="text" label={props.idiom.register.phone} ></TextField><p></p>
             <TextField id={CELLPHONE} type="text" label={props.idiom.register.cellphone} ></TextField><p></p>
             <TextField id={CITY} type="text" label={props.idiom.register.city} ></TextField><p></p>
             <TextField id={DISTRICT} type="text" label={props.idiom.register.district} ></TextField><p></p>
             <TextField id={ADDRESS} type="text" label={props.idiom.register.address} ></TextField><p></p>
             <TextField id={DATEOFBIRTH} type="date" label={props.idiom.register.dateOfBirth} ></TextField><p></p>
            </div>

            <div className='register-button'>
                <Button>{props.idiom.register.title + "!"}</Button><p></p>
            </div>
            <p className="register-messages">* dados de preenchimento obrigatório</p>
        </div>
  );
}

export default connect(idiomToProps)(Register);
