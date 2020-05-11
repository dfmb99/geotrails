import React, {FC, useCallback, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {Form} from "react-bootstrap";
import {PasswordChecker} from "../../utils/PasswordChecker";
import {connect} from "react-redux";
import {Button} from "@material-ui/core";
import './ChangePassword.css'
import {doResetPassword} from "../../http/http";
import AutoSnackbar, {AutoSnackbarProps} from "../../utils/AutoSnackbar";

interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const ChangePassword: FC<IProps> = (props) => {

    const PASSWORD = "password"
    const PASS_CONFIRM = "confirmation"
    const token = props.match.params.token
    const checker = new PasswordChecker(6)

    const [feedback, setFeedback] = useState({pwd: ' ', confirm: '  '})
    const [newPassword, setNewPassword] = useState<string>('')
    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, open: false})
        }, [snackbar]
    )

    const setConfirm = (event: any) => {
        let fieldValidationErrors = feedback;
        let pwd = event.target.value as string
        if (pwd !== newPassword) {
            setFeedback({...feedback, confirm: 'doesnt match'})
            fieldValidationErrors.pwd = 'dont match'
        } else
            setFeedback({...feedback, confirm: ' '})
    }

    const setPwd = (event: any) => {
        let fieldValidationErrors = feedback;

        let pwd = event.target.value as string
        let res = checker.evaluate(pwd).valueOf()
        setFeedback({...feedback, pwd: props.idiom.passEval[res]})
        if (res >= 4) {
            setNewPassword(pwd)
            fieldValidationErrors.pwd = props.idiom.passEval[res];
        } else
            setNewPassword('')
    }

    const submit = () => {
        alert(token)
        doResetPassword(token, newPassword).then(
            response => {
                setSnackbar({...snackbar, open: true, message: props.idiom.changepwd.success, type: "success"})
            },
            err => {
                if(err.status === 426) {
                    setSnackbar({...snackbar, open: true, message: props.idiom.changepwd.already, type: "error"})
                }
            }
        )
    }

    return (
        <div className='change-pass-wrapper'>
            <img className='img-wrapper' src={require('./../../assets/Logotipo.svg')}/>
            <p className='text-wrapper'>{props.idiom.changepwd.text}</p>
            <Form>
                <Form.Group controlId={PASSWORD}>
                    <Form.Text>{props.idiom.changepwd.password}</Form.Text>
                    <Form.Control type="password" placeholder=''
                                  onChange={(event: any) => setPwd(event)}/>
                    <Form.Control.Feedback type="invalid">{feedback.pwd}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group controlId={PASS_CONFIRM}>
                    <Form.Text>{props.idiom.changepwd.confirmation}</Form.Text>
                    <Form.Control type="password" placeholder=''
                                  onChange={(event: any) => setConfirm(event)}/>
                </Form.Group>
                <Button onClick={submit} className='button-wrapper'
                        disabled={feedback.confirm !== ' ' || newPassword === ''}>{props.idiom.changepwd.confirm}</Button>
            </Form>
            <AutoSnackbar callback={snackbarCallbackFunction} {...snackbar}/>
        </div>
    );
}

export default connect(idiomToProps)(ChangePassword);
