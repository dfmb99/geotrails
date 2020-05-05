import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import {LoginForm} from "../../../http/httpTypes";
import {loginUser} from "../../../http/http";
import "./Login.css";
import { Modal, Button, Form, InputGroup } from 'react-bootstrap';

import {MdClose} from "react-icons/all";

interface IProps extends IdiomProps {
    opened: boolean
    callback: any
}
interface Changed {
    username: boolean
    password: boolean
}
const Login : FC<IProps> = (props) => {

    const NAME = "NAME_GROUP"
    const PASSWORD = "PASSWORD_GROUP"

    const [open, setOpen] = useState<boolean>(false)
    const [hasChanged, setHasChanged] = useState<Changed>({username: false, password: false})
    const [validForm, setValidForm] = useState<LoginForm>({username: '', password: ''})
    const [submitActive, setSubmitActive] = useState<boolean>(true)

    useEffect(() => {
        setOpen(props.opened);
    }, [props.opened])

    const close = (feedback: any) => {
        setOpen(false)
        props.callback()
        setValidForm({username: '', password: ''})
        setSubmitActive(true)
        setHasChanged({username: false, password: false})
    }

    const submit = () => {
        setSubmitActive(false)
        setTimeout(() => setSubmitActive(true), 3000)
        loginUser(validForm).then(
            response => {
                close(response.headers.authorization)
            },
            err => {
                props.callback(err.status.toString())
            }
        )
    }

    const checkValidity = (event : any) =>{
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
  return (
      <Modal show={open} onHide={() => close(false)}
              onKeyPress={(event: any) => onKeyPress(event)}>
          <Modal.Header>Login</Modal.Header>
          <Modal.Body>
              <div className = 'login-modal-inputs-wrapper'>
              <Form>
              <Form.Group controlId="formBasicEmail">
                  <Form.Label>Username</Form.Label>
                  <Form.Control type="email" placeholder="Enter username" />
                  <Form.Text className="text-muted">
                      We'll never share your email with anyone else.
                  </Form.Text>
              </Form.Group>
              <Form.Group controlId="formBasicPassword">
                  <Form.Label>Password</Form.Label>
                  <Form.Control type="password" placeholder="Password" />
              </Form.Group>
              <Form.Group controlId="formBasicCheckbox">
                  <Form.Check type="checkbox" label="Check me out" />
              </Form.Group>
          </Form>
              </div>
          </Modal.Body>
          <Modal.Footer>
              <div className = 'login-buttons-wrapper'>
              <Button variant="primary" type="submit">
              Submit
            </Button>
              </div>
          </Modal.Footer>
      </Modal>
  );
}


export default connect(idiomToProps)(Login);
