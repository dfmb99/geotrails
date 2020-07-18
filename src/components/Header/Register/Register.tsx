import React, {FC, useEffect, useState} from 'react';
import {Button, Col, Form, InputGroup, Modal} from 'react-bootstrap';
import './Register.css'
import VisibilityOutlinedIcon from '@material-ui/icons/VisibilityOutlined';
import VisibilityOffIcon from '@material-ui/icons/VisibilityOff';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import {registerUser} from "../../../http/http";
import {PasswordChecker} from "../../../utils/PasswordChecker";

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
    country: string;
    phone: string;
    cellphone: string;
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
    country: string;
    phone: string;
    cellphone: string;
    dateOfBirth: string;
    role: number;
}

interface IFormValid {
    usernameValid: boolean
    nameValid: boolean;
    emailValid: boolean
    passwordValid: boolean
    confirmationValid: boolean
    addressValid: boolean;
    cityValid: boolean;
    countryValid: boolean;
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
    countryFocus: boolean;
    phoneFocus: boolean;
    cellphoneFocus: boolean;
    dateOfBirthFocus: boolean;
}

interface IShowPassword {
    type: string
    icon: any
}


const Register: FC<IProps> = (props) => {

    const USERNAME = "username"
    const NAME = "name"
    const EMAIL = "email"
    const PASSWORD = "password"
    const PASSWORD_CHECK = "confirmation"
    const CITY = "city"
    const COUNTRY = "district"
    const ADDRESS = "address"
    const PHONE = "phone"
    const CELLPHONE = "cellphone"
    const DATEOFBIRTH = "dateOfBirth"

    const checker = new PasswordChecker(6)
    const countries = require('./../../../assets/countries.json')

    const [open, setOpen] = useState<boolean>(false)
    const [submitable, setSubmitable] = useState<boolean>(false)
    const [submitActive, setSubmitActive] = useState<boolean>(true)
    const [showPassword, setShowPassword] = useState<IShowPassword>({type: 'password', icon: <VisibilityOffIcon/>})
    const [formError, setFormError] = useState<IFormError>({
        username: '',
        name: '',
        email: '',
        password: '',
        confirmation: '',
        address: '',
        city: '',
        country: '',
        phone: '',
        cellphone: '',
        dateOfBirth: ''
    });
    const [validForm, setValidForm] = useState<IFormInput>({
        username: '',
        name: '',
        email: '',
        password: '',
        confirmation: '',
        address: '',
        city: '',
        country: '',
        phone: '',
        cellphone: '',
        dateOfBirth: '',
        role: 0
    });
    const [formValid, setFormValid] = useState<IFormValid>({
        usernameValid: false,
        emailValid: false,
        nameValid: false,
        passwordValid: false,
        confirmationValid: false,
        addressValid: false,
        cityValid: false,
        countryValid: false,
        phoneValid: false,
        cellphoneValid: false,
        dateOfBirthValid: false
    });
    const [formFocus, setFormFocus] = useState<IFormFocus>({
        usernameFocus: false,
        emailFocus: false,
        nameFocus: false,
        passwordFocus: false,
        confirmationFocus: false,
        addressFocus: false,
        cityFocus: false,
        countryFocus: false,
        phoneFocus: false,
        cellphoneFocus: false,
        dateOfBirthFocus: false
    });

    useEffect(() => {
        setOpen(props.opened)
    }, [props.opened])

    const close = (feedback: any) => {
        setOpen(false)
        setShowPassword({type: 'password', icon: <VisibilityOffIcon/>})
        setValidForm({
            username: '',
            name: '',
            email: '',
            password: '',
            confirmation: '',
            address: '',
            city: '',
            country: '',
            phone: '',
            cellphone: '',
            dateOfBirth: '',
            role: 0
        })
        setFormError({
            username: '',
            name: '',
            email: '',
            password: '',
            confirmation: '',
            address: '',
            city: '',
            country: '',
            phone: '',
            cellphone: '',
            dateOfBirth: ''
        });
        setFormValid({
            usernameValid: false,
            emailValid: false,
            nameValid: false,
            passwordValid: false,
            confirmationValid: false,
            addressValid: false,
            cityValid: false,
            countryValid: false,
            phoneValid: false,
            cellphoneValid: false,
            dateOfBirthValid: false
        })
        setFormFocus({
            usernameFocus: false,
            emailFocus: false,
            nameFocus: false,
            passwordFocus: false,
            confirmationFocus: false,
            addressFocus: false,
            cityFocus: false,
            countryFocus: false,
            phoneFocus: false,
            cellphoneFocus: false,
            dateOfBirthFocus: false
        })
        setSubmitActive(false)
        props.callback(feedback)
    }


    const submit = () => {
        setSubmitActive(false)
        setSubmitActive(false)
        setTimeout(() => setSubmitActive(true), 5000)
        registerUser(validForm, props.idiom.idiom).then(
            response => {
                close("done")
                console.log(200)
            },
            err => {
               // close(err.status.toString())
                props.callback(err.status.toString())
                console.log(400)
            }
        )
    }


    const changeInputHandler = (e: any) => {
        const input = e.currentTarget;
        const value = input.value;
        const formId = input.id;

        switch (formId) {
            case USERNAME: {
                setValidForm({...validForm, username: value})
                break;
            }
            case NAME: {
                setValidForm({...validForm, name: value})
                break;
            }
            case EMAIL: {
                setValidForm({...validForm, email: value})
                break;
            }
            case PASSWORD: {
                setValidForm({...validForm, password: value})
                break;
            }
            case PASSWORD_CHECK: {
                setValidForm({...validForm, confirmation: value})
                break;
            }
            case CITY: {
                setValidForm({...validForm, city: value})
                break;
            }
            case COUNTRY: {
                setValidForm({...validForm, country: value})
                break;
            }
            case ADDRESS: {
                setValidForm({...validForm, address: value})
                break;
            }
            case PHONE: {
                setValidForm({...validForm, phone: value})
                break;
            }
            case CELLPHONE: {
                setValidForm({...validForm, cellphone: value})
                break;
            }
            case DATEOFBIRTH: {

                setValidForm({...validForm, dateOfBirth: value})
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
                setFormFocus({...formFocus, usernameFocus: true})

                break;
            }
            case NAME: {
                setFormFocus({...formFocus, nameFocus: true})
                break;
            }
            case EMAIL: {
                setFormFocus({...formFocus, emailFocus: true})
                break;
            }
            case PASSWORD: {
                setFormFocus({...formFocus, passwordFocus: true})

                break;
            }
            case PASSWORD_CHECK: {
                setFormFocus({...formFocus, confirmationFocus: true})
                break;
            }
            case ADDRESS: {
                setFormFocus({...formFocus, addressFocus: true})
                break;
            }
            case CITY: {
                setFormFocus({...formFocus, cityFocus: true})
                break;
            }
            case COUNTRY: {
                setFormFocus({...formFocus, countryFocus: true})
                break;
            }
            case PHONE: {
                setFormFocus({...formFocus, phoneFocus: true})
                break;
            }
            case CELLPHONE: {
                setFormFocus({...formFocus, cellphoneFocus: true})
                break;
            }
            case DATEOFBIRTH: {
                setFormFocus({...formFocus, dateOfBirthFocus: true})
                break;
            }
            default: {
                break;
            }
        }//switch end

    }
//validateFields
    useEffect(() => {
        setSubmitable(true)

        let fieldValidationErrors = formError;
        let upd_usernameValid = formValid.usernameValid;
        let upd_emailValid = formValid.emailValid;
        let upd_nameValid = formValid.nameValid;
        let upd_passwordValid = formValid.passwordValid;
        let upd_confirmationValid = formValid.confirmationValid;
        let upd_dateOfBirthValid = formValid.dateOfBirthValid;


        /*USERNAME VALIDATION*/
        if (validForm.username === '') {
            upd_usernameValid = false;
            fieldValidationErrors.username = props.idiom.register.needed + props.idiom.register.username;
            setSubmitable(false)
        } else {
            upd_usernameValid = true;
            fieldValidationErrors.username = "";

        }

        /*EMAIL VALIDATION*/
        //eslint-disable-next-line
        const emailRegex = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
        if (validForm.email.match(emailRegex) !== null) {
            upd_emailValid = true;
        } else {
            upd_emailValid = false;
            setSubmitable(false)
        }

        if (validForm.email === '') {
            fieldValidationErrors.email = props.idiom.register.needed + "email";
            setSubmitable(false)
        } else if (!upd_emailValid) {
            fieldValidationErrors.email = props.idiom.register.invalidEmail;
            setSubmitable(false)
        } else {
            fieldValidationErrors.email = "";
        }

        /*NAME VALIDATION*/
        if (validForm.name === '') {
            upd_nameValid = false;
            fieldValidationErrors.name = props.idiom.register.needed + props.idiom.register.name;
            setSubmitable(false)
        } else {
            upd_nameValid = true;
            fieldValidationErrors.name = "";
        }

        /*PASSWORD VALIDATION*/

        let res = checker.evaluate(validForm.password).valueOf()

        if (validForm.password === '') {
            fieldValidationErrors.password = props.idiom.register.needed + "password";
            setSubmitable(false)
        } else if (res < 4) {
            fieldValidationErrors.password = props.idiom.register.weakPass;
            setSubmitable(false)
        }
        else {
            upd_passwordValid = true;
            fieldValidationErrors.password = props.idiom.passEval[res];
        }

        upd_confirmationValid = validForm.password === validForm.confirmation && validForm.confirmation.length >= 6;

        if (validForm.confirmation === '') {
            fieldValidationErrors.confirmation = props.idiom.register.needed + props.idiom.register.conf;
            setSubmitable(false)
        } else if (!upd_confirmationValid) {
            fieldValidationErrors.confirmation = props.idiom.register.wrongConfirmation;
            setSubmitable(false)
        } else {
            fieldValidationErrors.confirmation = "";
        }


        let d = new Date(validForm.dateOfBirth)
        let d1 = new Date('01-01-1900')

           if(validForm.dateOfBirth !== '' && d.getTime() > Date.now()) {
                fieldValidationErrors.dateOfBirth = props.idiom.register.badDate;
                upd_dateOfBirthValid = false
            }
            else if(validForm.dateOfBirth !== '' && d.getTime() < d1.getTime()) {
                upd_dateOfBirthValid = false
                fieldValidationErrors.dateOfBirth = props.idiom.register.badDate;
        }
        else {
               upd_dateOfBirthValid = true
               fieldValidationErrors.dateOfBirth = "";
           }

        setFormError(fieldValidationErrors)
        setFormValid({
            usernameValid: upd_usernameValid,
            emailValid: upd_emailValid,
            nameValid: upd_nameValid,
            passwordValid: upd_passwordValid,
            confirmationValid: upd_confirmationValid,
            addressValid: true,
            cityValid: true,
            countryValid: true,
            phoneValid: true,
            cellphoneValid: true,
            dateOfBirthValid: upd_dateOfBirthValid
        })

    }, [validForm, formFocus])


    const showPasswordHandler = () => {
        if (showPassword.type === 'password') {
            setShowPassword({type: 'text', icon: <VisibilityOutlinedIcon/>})
        } else {
            setShowPassword({type: 'password', icon: <VisibilityOffIcon/>})
        }
    }

    const onKeyPress = (event: any) => {
        if (event.key === 'Enter' && submitable && validForm.username !== '' && validForm.name !== '' && validForm.password !== '' && validForm.email !== '')
            submit()
    }

    return (
        <Modal show={open} onHide={() => close(false)} backdropprops={{timeout: 500,}}
               onKeyPress={(event: any) => onKeyPress(event)}>
            <Modal.Header className="register-modal-header">{props.idiom.register.newAccount}</Modal.Header>
            <Modal.Body>
                <div>
                    <Form>
                        <Form.Group as={Form.Row}>
                            <Col>
                                <Form.Group controlId={USERNAME}>
                                    <Form.Text>{props.idiom.register.username}<b>*</b></Form.Text>
                                    <Form.Control type="text" placeholder={props.idiom.register.username}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}
                                                  isValid={formValid.usernameValid}
                                                  isInvalid={formFocus.usernameFocus && !formValid.usernameValid}/>
                                    <Form.Control.Feedback type="valid">{formError.username}</Form.Control.Feedback>
                                    <Form.Control.Feedback type="invalid">{formError.username}</Form.Control.Feedback>
                                </Form.Group>
                            </Col>
                            <Col>
                                <Form.Group controlId={NAME}>
                                    <Form.Text>{props.idiom.register.name}<b>*</b></Form.Text>
                                    <Form.Control type="text" placeholder={props.idiom.register.name}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}
                                                  isValid={formValid.nameValid}
                                                  isInvalid={formFocus.nameFocus && !formValid.nameValid}/>
                                    <Form.Control.Feedback type="invalid">{formError.name}</Form.Control.Feedback>
                                    <Form.Control.Feedback type="valid">{formError.name}</Form.Control.Feedback>
                                </Form.Group>
                            </Col>
                        </Form.Group>
                        <Form.Group controlId={EMAIL}>
                            <Form.Text>{props.idiom.register.email}<b>*</b></Form.Text>
                            <Form.Control type="text" placeholder={props.idiom.register.email}
                                          onChange={(event: any) => changeInputHandler(event)}
                                          onFocus={(event: any) => validateFocusFields(event)}
                                          isValid={formValid.emailValid}
                                          isInvalid={formFocus.emailFocus && !formValid.emailValid}/>
                            <Form.Control.Feedback type="invalid">{formError.email}</Form.Control.Feedback>
                            <Form.Control.Feedback type="valid">{formError.email}</Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group as={Form.Row}>
                            <Col style={{maxWidth: '90vh'}}>
                                <Form.Group controlId={PASSWORD} style={{maxWidth: '90vh'}}>
                                    <Form.Text>{props.idiom.register.password}<b>*</b></Form.Text>
                                    <Form.Control style={{maxWidth: '85vh'}} type={showPassword.type}
                                                  placeholder={props.idiom.register.password}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}
                                                  isValid={formValid.passwordValid}
                                                  isInvalid={formFocus.passwordFocus && !formValid.passwordValid}/>
                                    <Form.Control.Feedback type="invalid">{formError.password}</Form.Control.Feedback>
                                    <Form.Control.Feedback type="valid">{formError.password}</Form.Control.Feedback>
                                </Form.Group>
                            </Col>
                            <Col style={{maxWidth: '7vh', marginTop: '5%'}}>
                                <InputGroup.Text
                                    style={{'backgroundColor': 'transparent', 'cursor': 'pointer', 'border': 'none'}}
                                    onClick={showPasswordHandler}> {showPassword.icon}</InputGroup.Text>
                            </Col>
                        </Form.Group>
                        <Form.Group as={Form.Row}>
                            <Col style={{maxWidth: '90vh'}}>
                                <Form.Group controlId={PASSWORD_CHECK}>
                                    <Form.Text>{props.idiom.register.confirmation}<b>*</b></Form.Text>
                                    <Form.Control style={{maxWidth: '85vh'}} type={showPassword.type}
                                                  placeholder={props.idiom.register.confirmation}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}
                                                  isValid={formValid.confirmationValid}
                                                  isInvalid={formFocus.confirmationFocus && !formValid.confirmationValid}/>
                                    <Form.Control.Feedback
                                        type="invalid">{formError.confirmation}</Form.Control.Feedback>
                                    <Form.Control.Feedback type="valid">{formError.confirmation}</Form.Control.Feedback>
                                </Form.Group>
                            </Col>
                            <Col style={{maxWidth: '7vh', marginTop: '5%'}}>
                                <InputGroup.Text
                                    style={{'backgroundColor': 'transparent', 'cursor': 'pointer', 'border': 'none'}}
                                    onClick={showPasswordHandler}> {showPassword.icon}</InputGroup.Text>
                            </Col>
                        </Form.Group>
                        <Form.Group as={Form.Row}>
                            <Col>
                                <Form.Group controlId={PHONE}>
                                    <Form.Text>{props.idiom.register.phone}</Form.Text>
                                    <Form.Control type="text" placeholder={props.idiom.register.phone}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}/>
                                </Form.Group>
                            </Col>
                            <Col>
                                <Form.Group controlId={CELLPHONE}>
                                    <Form.Text>{props.idiom.register.cellphone}</Form.Text>
                                    <Form.Control type="text" placeholder={props.idiom.register.cellphone}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}/>
                                </Form.Group>
                            </Col>
                        </Form.Group>
                        <Form.Group as={Form.Row}>
                            <Col>
                                <Form.Group controlId={COUNTRY}>
                                    <Form.Text>{props.idiom.register.country}</Form.Text>
                                    <Form.Control as="select"
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}>
                                        <option selected disabled>{props.idiom.register.country}</option>
                                        {Object.keys(countries).map((k) => (
                                            <option>{k}</option>
                                        ))}
                                    </Form.Control>
                                </Form.Group>
                            </Col>
                            <Col>
                                <Form.Group controlId={CITY}>
                                    <Form.Text>{props.idiom.register.city}</Form.Text>
                                    <Form.Control as="select" disabled={validForm.country === ''}
                                                  onChange={(event: any) => changeInputHandler(event)}
                                                  onFocus={(event: any) => validateFocusFields(event)}>
                                        <option selected disabled>{props.idiom.register.city}</option>
                                        {validForm.country !== '' && countries[validForm.country].map((v: string) => (
                                            <option>{v}</option>
                                        ))}
                                    </Form.Control>
                                </Form.Group>
                            </Col>
                        </Form.Group>
                        <Form.Group controlId={ADDRESS}>
                            <Form.Text>{props.idiom.register.address}</Form.Text>
                            <Form.Control type="text" placeholder={props.idiom.register.address}
                                          onChange={(event: any) => changeInputHandler(event)}
                                          onFocus={(event: any) => validateFocusFields(event)}/>
                        </Form.Group>
                        <Form.Group controlId={DATEOFBIRTH}>
                            <Form.Text>{props.idiom.register.dateOfBirth}</Form.Text>
                            <Form.Control type="date" placeholder={props.idiom.register.dateOfBirth}
                                          onChange={(event: any) => changeInputHandler(event)}
                                          onFocus={(event: any) => validateFocusFields(event)}
                                          isValid={validForm.dateOfBirth !== '' ? formValid.dateOfBirthValid : false}
                                          isInvalid={validForm.dateOfBirth !== '' ? formFocus.dateOfBirthFocus && !formValid.dateOfBirthValid : false}/>
                                <Form.Control.Feedback type="invalid">{formError.dateOfBirth}</Form.Control.Feedback>
                                <Form.Control.Feedback type="valid">{formError.dateOfBirth}</Form.Control.Feedback>
                        </Form.Group>
                        <Form.Text style={{color: "#3e8e41", fontWeight:"bold"}}>{props.idiom.register.mandatory}</Form.Text>
                    </Form>
                </div>
            </Modal.Body>
            <Modal.Footer>
                <div className='register-button'>
                    <Button disabled={!submitable} onClick={submit}>{props.idiom.register.title + "!"}</Button>
                </div>
            </Modal.Footer>
        </Modal>
    );
}


export default connect(idiomToProps)(Register);
