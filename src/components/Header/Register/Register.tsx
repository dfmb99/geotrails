import React, {FC, useEffect, useState} from 'react';
import { Modal, Button, Form, Col, FormText, InputGroup } from 'react-bootstrap';
import './Register.css'
import VisibilityOffIcon from '@material-ui/icons/VisibilityOff';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import {Backdrop, Fade} from "@material-ui/core";




interface IProps extends IdiomProps {
    opened: boolean;
    callback: any;
}


interface IFormError {
    username: string
    name: String;
    email: string
    password: string
    confirmation: string
    address: string;
    city: string;
    district: string;
    phone: string | null;
    cellphone: string | null;
    dateOfBirth: string;
}

interface IFormInput {
    username: string
    name: string;
    email: string
    password: string
    confirmation: string
    address: string;
    city: string;
    district: string;
    phone: string | null;
    cellphone: string | null;
    dateOfBirth: string;
}
interface IFormValid {
    usernameValid: boolean
    nameValid: boolean;
    emailValid: boolean
    passwordValid: boolean
    confirmationValid: boolean
    addressValid: boolean;
    cityValid: boolean;
    districtValid: boolean;
    phoneValid: boolean;
    cellphoneValid: boolean;
    dateOfBirthValid: boolean;
}

interface IFormFocus {
    usernameFocus: boolean
    nameFocus: boolean
    emailFocus: boolean
    passwordFocus: boolean
    confirmationFocus: boolean
    addressFocus: boolean;
    cityFocus: boolean;
    districtFocus: boolean;
    phoneFocus: boolean;
    cellphoneFocus: boolean;
    dateOfBirthFocus: boolean;
}


interface IShowPassword {
    type: string
    icon: any
}


const Register: FC<IProps> = (props) => {

    let ref = React.useRef<any>(null)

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


    const [open, setOpen] = useState<boolean>(false)
    const [formSubmitValid, setFormSubmitValid] = useState<boolean>(false);
    const [formError, setFormError] = useState<IFormError>({  username: '', name: '', email: '', password: '', confirmation: '', address: '', city: '', district:'' ,phone: '', cellphone: '', dateOfBirth: '' });
    const [formInput, setFormInput] = useState<IFormInput>({ username: '', name: '', email: '', password: '', confirmation: '', address: '', city: '', district:'' ,phone: '', cellphone: '', dateOfBirth: '' });
    const [formValid, setFormValid] = useState<IFormValid>({  usernameValid: false, emailValid: false, nameValid: false, passwordValid: false, confirmationValid: false, addressValid: false, cityValid: false,districtValid: false, phoneValid: false, cellphoneValid: false, dateOfBirthValid: false });
    const [formFocus, setFormFocus] = useState<IFormFocus>({ usernameFocus: false, emailFocus: false, nameFocus: false, passwordFocus: false, confirmationFocus: false, addressFocus: false, cityFocus: false, districtFocus: false, phoneFocus: false, cellphoneFocus: false, dateOfBirthFocus: false  });

    useEffect(() => {
        setOpen(props.opened)
    }, [props.opened])

    const close = (feedback: any) => {
        setOpen(false)
       // setValidForm({username: '', password: '', email: '', dateOfBirth: START_DATE, role: 0})
      //  setHasChanged({username: false, password: false, email: false, dob: false, pic: false})
      //  setErrors({username: ' ', password: ' ', passwordCheck: ' ', email: ' ', dob: ' '})
       // setSubmitActive(false)
        props.callback(feedback)
    }

    const changeInputHandler = (e: any) => {
        const input = e.currentTarget;
        const value = input.value;
        const formId = input.id;

        switch (formId) {
            case USERNAME: {
                setFormInput({ ...formInput, username: value })
                break;
            }
            case NAME: {
                setFormInput({ ...formInput, name: value })
                break;
            }
            case EMAIL: {
                setFormInput({ ...formInput, email: value })
                break;
            }
            case PASSWORD: {
                setFormInput({ ...formInput, password: value })
                break;
            }
            case PASSWORD_CHECK: {
                setFormInput({ ...formInput, confirmation: value })
                break;
            }
            case CITY: {
                setFormInput({ ...formInput, city: value })
                break;
            }
            case DISTRICT: {
                setFormInput({ ...formInput, district: value })
                break;
            }
            case ADDRESS: {
                setFormInput({ ...formInput, address: value })
                break;
            }
            case PHONE: {
                setFormInput({ ...formInput, phone: value })
                break;
            }
            case CELLPHONE: {
                setFormInput({ ...formInput, cellphone: value })
                break;
            }
            case DATEOFBIRTH: {
                setFormInput({ ...formInput, dateOfBirth: value })
                break;
            }

            default: {
                break;
            }
        }//switch end
    }


    const validateFocusFields = (e: any) => {
        const input = e.currentTarget;
        const value = input.value;
        const formId = input.id;

        switch (formId) {
            case USERNAME: {
                setFormFocus({ ...formFocus, usernameFocus: true })

                break;
            }
            case NAME: {
                setFormFocus({ ...formFocus, nameFocus: true })
                break;
            }
            case EMAIL: {
                setFormFocus({ ...formFocus, emailFocus: true })

                break;
            }
            case PASSWORD: {
                setFormFocus({ ...formFocus, passwordFocus: true })

                break;
            }
            case PASSWORD_CHECK: {
                setFormFocus({ ...formFocus, confirmationFocus: true })
                break;
            }
            case ADDRESS: {
                setFormFocus({ ...formFocus, addressFocus: true })
                break;
            }
            case CITY: {
                setFormFocus({ ...formFocus, cityFocus: true })
                break;
            }
            case DISTRICT: {
                setFormFocus({ ...formFocus, districtFocus: true })
                break;
            }
            case PHONE: {
                setFormFocus({ ...formFocus, phoneFocus: true })
                break;
            }
            case CELLPHONE: {
                setFormFocus({ ...formFocus, cellphoneFocus: true })
                break;
            }
            case DATEOFBIRTH: {
                setFormFocus({ ...formFocus, dateOfBirthFocus: true })
                break;
            }
            default: {
                break;
            }
        }//switch end

    }
//validateFields
    useEffect(() => {

        let fieldValidationErrors = formError;
        let upd_usernameValid = formValid.usernameValid;
        let upd_emailValid = formValid.emailValid;
        let upd_nameValid = formValid.nameValid;
        let upd_passwordValid = formValid.passwordValid;
        let upd_confirmationValid = formValid.confirmationValid;
        let upd_cellphoneValid = formValid.cellphoneValid;
        let upd_phoneValid = formValid.phoneValid;
        let upd_cityValid = formValid.cityValid;
        let upd_districtValid = formValid.districtValid;
        let upd_addressValid = formValid.addressValid;
        let upd_dateOfBirthValid = formValid.dateOfBirthValid;



        /*USERNAME VALIDATION*/
        if (formInput.username === '') {
            upd_usernameValid = false;
            fieldValidationErrors.username = props.idiom.register.needed + "nome de Utilizador";
        } else {
            upd_usernameValid = true;
            fieldValidationErrors.username = "";
        }


        /*EMAIL VALIDATION*/
        //eslint-disable-next-line
        const emailRegex = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
        if (formInput.email.match(emailRegex) !== null) {
            upd_emailValid = true;
        } else {
            upd_emailValid = false;
        }

        if (formInput.email === '') {
            fieldValidationErrors.email = props.idiom.register.needed + "email";
        } else if (!upd_emailValid) {
            fieldValidationErrors.email = props.idiom.register.invalidEmail;
        } else {
            fieldValidationErrors.email = "";
        }

        /*NAME VALIDATION*/
        if (formInput.name === '') {
            upd_nameValid = false;
            fieldValidationErrors.name = props.idiom.register.needed + "nome";
        } else {
            upd_nameValid = true;
            fieldValidationErrors.name = "";
        }

        /*PASSWORD VALIDATION*/
        upd_passwordValid = formInput.password.length >= 6;

        if (formInput.password === '') {
            fieldValidationErrors.password = props.idiom.register.needed +"password";
        } else if (!upd_passwordValid) {
            fieldValidationErrors.password = props.idiom.register.weakPass;
        } else {
            fieldValidationErrors.password = props.idiom.register.strongPass;
        }

        upd_confirmationValid = formInput.password === formInput.confirmation && formInput.confirmation.length >= 6;

        if (formInput.confirmation === '') {
            fieldValidationErrors.confirmation = props.idiom.register.needed + "confirmação de palavra-passe";
        } else if (!upd_confirmationValid) {
            fieldValidationErrors.confirmation = props.idiom.register.wrongConfirmation;
        } else {
            fieldValidationErrors.confirmation = "";
        }

        setFormError(fieldValidationErrors)
       setFormValid({ usernameValid: upd_usernameValid, emailValid: upd_emailValid, nameValid: upd_nameValid,  passwordValid: upd_passwordValid, confirmationValid: upd_confirmationValid,  addressValid: true, cityValid: true,districtValid: true, phoneValid: true, cellphoneValid: true, dateOfBirthValid: true })

    }, [formInput, formFocus])


    const [submitActive, setSubmitActive] = useState<boolean>(true)


  return (
      <Modal size="lg" show={open} onHide={() => close(false)} closeAfterTransition style={{'overflowY': 'scroll'}}
             BackdropComponent={Backdrop} BackdropProps={{timeout: 500,}} >
        <div className="register-wrapper">
            <p className="register-title" >{props.idiom.register.title}</p>
            <div className="register-input" >
                <Form.Group controlId={USERNAME} as={Form.Row}>
                        <Form.Label>{"*"}</Form.Label>
                        <Form.Control  type="text" placeholder={props.idiom.register.username}
                                      onChange={(event: any) =>  changeInputHandler(event)}
                                      onFocus={(event: any) => validateFocusFields(event)}
                                      isValid={formValid.usernameValid}
                                      isInvalid={formFocus.usernameFocus && !formValid.usernameValid} />
                        <Form.Control.Feedback type="valid">{formError.username}</Form.Control.Feedback>
                        <Form.Control.Feedback type="invalid">{formError.username}</Form.Control.Feedback>
                    </Form.Group>
                <Form.Group controlId={EMAIL} as={Form.Row}>
                    <Form.Label>{ "* "}</Form.Label>
                    <Form.Control type="text" placeholder={props.idiom.register.email}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}
                                  isValid={formValid.emailValid}
                                  isInvalid={formFocus.emailFocus && !formValid.emailValid} />
                    <Form.Control.Feedback type="invalid">{formError.email}</Form.Control.Feedback>
                    <Form.Control.Feedback type="valid">{formError.email}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group controlId={NAME} as={Form.Row}>
                    <Form.Label>{ "* " }</Form.Label>
                    <Form.Control type="text" placeholder={props.idiom.register.name}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}
                                  isValid={formValid.nameValid}
                                  isInvalid={formFocus.nameFocus && !formValid.nameValid} />
                    <Form.Control.Feedback type="invalid">{formError.name}</Form.Control.Feedback>
                    <Form.Control.Feedback type="valid">{formError.name}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group controlId={PASSWORD} as={Form.Row}>
                    <Form.Label>{ "* " }</Form.Label>
                    <Form.Control type="password" placeholder={props.idiom.register.password}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}
                                  isValid={formValid.passwordValid}
                                  isInvalid={formFocus.passwordFocus && !formValid.passwordValid} />
                    <Form.Control.Feedback type="invalid">{formError.password}</Form.Control.Feedback>
                    <Form.Control.Feedback type="valid">{formError.password}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group controlId={PASSWORD_CHECK} as={Form.Row}>
                    <Form.Label>{ "* "}</Form.Label>
                    <Form.Control type="password" placeholder={props.idiom.register.confirmation}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}
                                  isValid={formValid.confirmationValid}
                                  isInvalid={formFocus.confirmationFocus && !formValid.confirmationValid} />
                    <Form.Control.Feedback type="invalid">{formError.confirmation}</Form.Control.Feedback>
                    <Form.Control.Feedback type="valid">{formError.confirmation}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group controlId={PHONE}>
                    <Form.Control type="text" placeholder={props.idiom.register.phone}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)} />
                </Form.Group>
                <Form.Group controlId={CELLPHONE}>
                    <Form.Control type="text" placeholder={props.idiom.register.cellphone}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}/>
                </Form.Group>
                <Form.Group controlId={CITY}>
                    <Form.Control type="text" placeholder={props.idiom.register.city}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}/>
                </Form.Group>
                <Form.Group controlId={DISTRICT}>
                    <Form.Control type="text" placeholder={props.idiom.register.district}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}/>
                </Form.Group>
                <Form.Group controlId={ADDRESS}>
                    <Form.Control type="text" placeholder={props.idiom.register.address}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)} />
                </Form.Group>
                <Form.Group controlId={DATEOFBIRTH}>
                    <Form.Control type="date" placeholder={props.idiom.register.dateOfBirth}
                                  onChange={(event: any) =>  changeInputHandler(event)}
                                  onFocus={(event: any) => validateFocusFields(event)}
                                  isValid={formValid.dateOfBirthValid}
                                  isInvalid={formFocus.dateOfBirthFocus && !formValid.dateOfBirthValid} />
                    <Form.Control.Feedback type="invalid">{formError.dateOfBirth}</Form.Control.Feedback>
                </Form.Group>
            </div>

             <div className='register-button'>
                <Button>{props.idiom.register.title + "!"}</Button><p></p>
            </div>
            <p className="register-messages" >* dados de preenchimento obrigatório</p>
        </div>
          </Modal>
  );
}

export default connect(idiomToProps)(Register);
