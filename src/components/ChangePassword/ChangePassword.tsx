import React, {FC, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {feedbackToProps, IdiomFeedbackProps, idiomToProps} from "../../store/appStore";
import {Form} from "react-bootstrap";
import {PasswordChecker} from "../../utils/PasswordChecker";
import {connect} from "react-redux";
import {Button} from "@material-ui/core";
import './ChangePassword.css'
import {doResetPassword} from "../../http/http";

interface IProps extends RouteComponentProps<any>, IdiomFeedbackProps {

}

const ChangePassword: FC<IProps> = (props) => {

    const PASSWORD = "password"
    const PASS_CONFIRM = "confirmation"
    const token = props.match.params.token
    const checker = new PasswordChecker(6)

    const [feedback, setFeedback] = useState({pwd: ' ', confirm: '  '})
    const [newPassword, setNewPassword] = useState<string>('')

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
        doResetPassword(token, newPassword).then(
            response => {
                props.setFeedback({isOpen: true, message: props.idiom.changepwd.success, type: "success"})
                props.history.push('/')
            },
            err => {
                if(err.status === 426) {
                    props.setFeedback({isOpen: true, message: props.idiom.changepwd.already, type: "error"})
                }
            }
        )
    }

    return (
        <div className='change-pass-wrapper'>
            <img alt='alternate' className='img-wrapper' src={require('./../../assets/Logotipo.svg')}/>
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
        </div>
    );
}

export default connect(idiomToProps, feedbackToProps)(ChangePassword);
