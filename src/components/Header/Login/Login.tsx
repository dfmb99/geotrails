import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import {LoginForm} from "../../../http/httpTypes";
import {loginUser, registerWidth} from "../../../http/http";
import "./Login.css";
import {Button, Form, Modal} from 'react-bootstrap';
import {GoogleLogin} from 'react-google-login'
import FacebookLogin from 'react-facebook-login'
import {FaFacebook, FcGoogle} from "react-icons/all";

interface IProps extends IdiomProps {
    opened: boolean
    callback: any
}

interface Changed {
    username: boolean
    password: boolean
}

const Login: FC<IProps> = (props) => {

    const NAME = "NAME_GROUP"
    const PASSWORD = "PASSWORD_GROUP"

    const [open, setOpen] = useState<boolean>(false)
    const [hasChanged, setHasChanged] = useState<Changed>({username: false, password: false})
    const [validForm, setValidForm] = useState<LoginForm>({username: '', password: ''})
    const [submitActive, setSubmitActive] = useState<boolean>(true)

    useEffect(() => {
        setOpen(props.opened);
    }, [props.opened])

    const close = (feedback: any, data: string) => {
        setOpen(false)
        props.callback(feedback, data)
        setValidForm({username: '', password: ''})
        setSubmitActive(true)
        setHasChanged({username: false, password: false})
    }

    const submit = () => {
        setSubmitActive(false)
        setTimeout(() => setSubmitActive(true), 3000)
        loginUser(validForm, props.idiom.idiom).then(
            response => {
                if (response.data !== null && response.data !== undefined)
                    close(response.headers.authorization, response.data)
                else
                    close(response.headers.authorization, "")
            },
            err => {
                props.callback(err.status.toString(), validForm.username)
            }
        )
    }

    const checkValidity = (event: any) => {
        event.preventDefault()
        event.stopPropagation()
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch (id) {
            case NAME:
                setHasChanged({...hasChanged, username: true})
                if (value !== '')
                    setValidForm({...validForm, username: value as string})
                else
                    setValidForm({...validForm, username: ''})
                break;
            case PASSWORD:
                setHasChanged({...hasChanged, password: true})
                if (value !== '')
                    setValidForm({...validForm, password: value as string})
                else
                    setValidForm({...validForm, password: ''})

        }
    }
    const onKeyPress = (event: any) => {
        if (event.key === 'Enter' && validForm.username !== '' && validForm.password !== '')
            submit()
    }

    const responseGoogle = (response: any) => {
        registerWidth({
            username: response.profileObj.name,
            id: response.profileObj.googleId,
            email: response.profileObj.email,
            photo: response.profileObj.imageUrl,
            name: response.profileObj.givenName + ' ' + response.profileObj.familyName,
            type: 'google'
        }, props.idiom.idiom).then(
            response => {
                close(response.headers.authorization, response.data)
            }
        )
    }

    const responseFacebook = (response: any) => {
        registerWidth({
            username: response.name, id: response.id, email: response.email,
            photo: response.picture.data.url, name: response.name, type: 'facebook'
        }, props.idiom.idiom).then(
            response => {
                close(response.headers.authorization, response.data)
            }
        )
    }

    return (
        <Modal show={open} onHide={() => close(false, "")}
               onKeyPress={(event: any) => onKeyPress(event)}>
            <Modal.Header className='login-header'>{props.idiom.login.title}</Modal.Header>
            <Modal.Body>
                <div className='login-modal-inputs-wrapper'>
                    <Form>
                        <Form.Group controlId={NAME}>

                            <Form.Text>{props.idiom.login.username}</Form.Text>
                            <Form.Control type="username" placeholder={props.idiom.login.insert}
                                          onChange={(event: any) => checkValidity(event)}/>
                        </Form.Group>
                        <Form.Group controlId={PASSWORD}>
                            <Form.Text>{props.idiom.login.password} </Form.Text>
                            <Form.Control type="password" placeholder={props.idiom.login.password}
                                          onChange={(event: any) => checkValidity(event)}/>
                            <span onClick={() => close('forgot', "")} style={
                                {color: 'dodgerblue', textDecoration: 'underline', cursor: 'pointer', fontSize: 'small'}
                            }>{props.idiom.login.forgot}</span>
                        </Form.Group>
                    </Form>
                </div>
            </Modal.Body>
            <Modal.Footer>
                <GoogleLogin clientId="280810228711-f441idkt4e9up19ghtkp2lii6l4k7525.apps.googleusercontent.com"
                             render={renderProps => (
                                 <FcGoogle onClick={renderProps.onClick}
                                           style={{
                                               backgroundColor: 'white',
                                               cursor: 'pointer',
                                               width: '8vh',
                                               height: '8vh'
                                           }}/>
                             )}
                             onSuccess={responseGoogle} onFailure={responseGoogle} cookiePolicy={'single_host_origin'}
                />
                <FacebookLogin textButton={''} appId="273837627136329" fields="name,email,picture"
                               callback={responseFacebook} buttonStyle={{backgroundColor: 'white', border: 'none'}}
                               icon={<FaFacebook
                                   style={{color: '#3B5998', cursor: 'pointer', width: '7vh', height: '7vh'}}/>}
                />
                <div className='login-buttons-wrapper'>
                    <Button type="submit" onClick={submit}>
                        {props.idiom.login.login}
                    </Button>
                </div>
            </Modal.Footer>
        </Modal>
    );
}

export default connect(idiomToProps)(Login);