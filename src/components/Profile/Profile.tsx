import React, {FC, useCallback, useEffect, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import AutoSnackbar, {AutoSnackbarProps} from "../utils/AutoSnackbar";
import {Col, Form} from 'react-bootstrap';
import {PasswordChanger, ProfileForm, User} from "../../http/httpTypes";
import {PasswordChecker} from "../utils/PasswordChecker";
import {deleteUser, getUser, logoutUser, setPassword, setProfilePic, updateUser} from "../../http/http";
import {Button, Dialog, DialogActions, DialogContent, DialogTitle, List, ListItem} from "@material-ui/core";
import {connect} from "react-redux";
import {MdAccountBox} from "react-icons/md";
import './Profile.css'


interface IProps extends RouteComponentProps<any>, StoreProps {
}


const Profile: FC<IProps> = (props) => {

    const EMAIL = "email"
    const NAME = "name"
    const CITY = "city"
    const DISTRICT = "district"
    const ADDRESS = "address"
    const PHONE = "phone"
    const CELLPHONE = "cellphone"
    const PASSWORD = "password"
    const OLD_PASSWORD = "old_password"
    const PASS_CONFIRM = "confirmation"
    const checker = new PasswordChecker(6)
    const [user, setUser]= useState<User>({
        username: '',
        name: '',
        email: '',
        password: '',
        phone: '',
        cellPhone: '',
        city: '',
        district: '',
        address: '',
        dateOfBirth: '',
        photo: '',
        start:'',
        role: 0
    })

    const [profile, setProfile] = useState<ProfileForm>({
        username: '',
        name: '',
        email: '',
        phone: '',
        cellPhone: '',
        city: '',
        district: '',
        address: '',
        dateOfBirth: ''
    })

    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })

    const [isTimeout, setIsTimeout] = useState<boolean>(false)
    const [passChange, setPassChange] = useState<boolean>(false)
    const [newPassword, setNewPassword] = useState<PasswordChanger>({username: '', old: '', pwd: ''})
    const [newPic, setNewPic] = useState<boolean>(false)
    const [feedback, setFeedback] = useState({pwd: ' ', confirm: '  '})
    const [deletedInfo, setDeletedInfo] = useState<boolean>(false)

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, open: false})
        }, [snackbar]
    )

    const retToHome = () => {
        setDeletedInfo(false)
        setIsTimeout(false)
        setPassChange(false)
        //     setNewPassword({newPwd: '', old: ''})
        setFeedback({pwd: ' ', confirm: ' '})
        props.history.push('/')
    }


    useEffect(() => {
        if (props.token !== '')
            getUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setUser(response.data)
                    setProfile(response.data)
                    console.log(response.data)
                },
                err => {

                }
            )
    }, [props.token, props.user])

    useEffect(() => {
        if(props.token === '' || props.role <= 1) props.history.push('/')
    }, [props.token, props.role, props.history])


    const set = (event: any) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch (id) {
            case NAME:
                setProfile({...profile, name: value})
                break
            case CITY:
                setProfile({...profile, city: value})
                break
            case DISTRICT:
                setProfile({...profile, district: value})
                break
            case ADDRESS:
                setProfile({...profile, address: value})
                break
            case PHONE:
                setProfile({...profile, phone: value})
                break
            case CELLPHONE:
                setProfile({...profile, cellPhone: value})
                break
        }
    }

    const setUpdate = (event: any) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch (id) {
            case NAME:
                setUser({...user, name: value})
                break
            case CITY:
                setUser({...user, city: value})
                break
            case DISTRICT:
                setUser({...user, district: value})
                break
            case ADDRESS:
                setUser({...user, address: value})
                break
            case PHONE:
                setUser({...user, phone: value})
                break
            case CELLPHONE:
                setUser({...user, cellPhone: value})
                break
        }
    }


    const logout = () => {
        logoutUser(props.token, props.idiom.idiom).then(
            response => {
                console.log(logout)
                localStorage.clear()
                props.logout()
                props.history.push('/')
                setSnackbar({...snackbar, open: true, type: "success", message: "success"})
            },
            err => {
                localStorage.clear()
                props.logout()
                props.history.push('/')
                setSnackbar({...snackbar, open: true, type: "warning", message: "Sessão expirada"})
            }
        )
    }

    const delHandler = () => {
        if (deletedInfo) setDeletedInfo(false)
        else setDeletedInfo(true)
    }

    const delProfile = () => {
        if (props.token !== '')
            deleteUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setSnackbar({...snackbar, open: true, type: "success", message: props.idiom.profile.deleted})
                    setDeletedInfo(true)
                    localStorage.clear()
                    props.logout()
                    props.history.push('/')
                }
            )
    }

    const update = () => {
        setIsTimeout(true)
        setTimeout(() => setIsTimeout(false), 5000)
        console.log(user)
        if (props.token !== '')
            updateUser(props.token, user, props.idiom.idiom).then(
                response => {
                    setProfile(response.data)
                    setUser(response.data)
                    setSnackbar({...snackbar, open: true, type: "success", message: props.idiom.profile.edited})
                }
            )
    }

    const setConfirm = (event: any) => {
        let fieldValidationErrors = feedback;
        let pwd = event.target.value as string
        if (pwd !== newPassword.pwd) {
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
            setNewPassword({...newPassword, pwd: pwd, username: profile.username})
            fieldValidationErrors.pwd = props.idiom.passEval[res];
        } else
            setNewPassword({...newPassword, pwd: ''})
    }

    const close = (feedback: boolean) => {
        if (feedback && props.token !== '') {
            setPassword(props.token, newPassword, props.idiom.idiom).then(
                response => {
                    setSnackbar({...snackbar, type: "success", open: true, message: props.idiom.profile.changed})
                },
                err => {
                    if (err.status === 403)
                        setSnackbar({...snackbar, type: "error", open: true, message: props.idiom.profile.wrongpwd})
                }
            )
        }
        // reset
        setFeedback({pwd: ' ', confirm: '  '})
        setNewPassword({username: '', old: '', pwd: ''})
        setPassChange(false)
    }
    const picHandler = () => {
        if (!newPic) setNewPic(true)
        else setNewPic(false)
    }

    const changePic = (event: any) => {
        const data = new FormData()
        data.append('file', event.target.files[0])
        console.log(data)
        if (props.token !== '')
            setProfilePic(props.token, props.user, data, props.idiom.idiom).then(
                response => {
                    setUser({...user, photo: response.data})
                    setSnackbar({...snackbar, type: "success", open: true, message: props.idiom.profile.changed})
                    setNewPic(false)
                },
                err => {
                }
            )
    }

    return (
        <div className='my-profile-wrapper'>
            <div>
                <div className="profile-menu-wrapper">
                    <div className='welcome-text'>{profile.username} </div>
                    { user.photo !== '' ?
                        <img className='profile-pic' src={user.photo}/>
                        :
                        <MdAccountBox className='profile-icon'/>
                    }
                    <List className='profile-menu'>
                        <div className='buttons-wrapper'>
                            <ListItem button onClick={picHandler}>
                                <span className='buttons-text'>{props.idiom.profile.changePic}</span>
                            </ListItem>
                            {newPic == true ?
                                <div className="custom-file">
                                    <>
                                        <input type="file" className="custom-file-input" id="customFile"
                                               onChange={(event: any) => changePic(event)}/>
                                        <label className="custom-file-label">{props.idiom.profile.choosePic}</label>
                                    </>
                                </div>
                                : null}
                            <ListItem button onClick={() => setPassChange(true)}>
                                <span className='buttons-text'>{props.idiom.profile.changePass}</span>
                            </ListItem>
                            <ListItem button onClick={logout}>
                                <span className='buttons-text'>{props.idiom.profile.logout}</span>
                            </ListItem>
                            <ListItem button onClick={delHandler}>
                                <span className='buttons-text'>{props.idiom.profile.delete}</span>
                            </ListItem>
                            {deletedInfo == true ?
                                <div className='confirm-delete-buttons'>
                                    <>
                                        <button type='reset' className="delete-button"
                                                onClick={delProfile}>{props.idiom.profile.delete}</button>
                                        <button className="delete-button"
                                                onClick={delHandler}>{props.idiom.profile.cancel}</button>
                                    </>
                                </div>
                                : null}
                        </div>
                    </List>
                </div>
                <div className='displays-flex-wrapper'>
                    <Form.Group controlId={NAME}>
                        <Form.Text className="text-muted">{props.idiom.profile.name}</Form.Text>
                        <Form.Control type="text" placeholder={user.name}
                                      onChange={(event: any) => setUpdate(event)}/>
                    </Form.Group>
                    <Form.Group controlId={EMAIL}>
                        <Form.Text className="text-muted">{props.idiom.profile.email}</Form.Text>
                        <Form.Control type="text" placeholder={user.email} disabled={true}/>
                    </Form.Group>
                    <Form.Group as={Form.Row}>
                        <Col>
                            <Form.Group controlId={PHONE}>
                                <Form.Text className="text-muted">{props.idiom.profile.phone}</Form.Text>
                                <Form.Control type="text" placeholder={user.phone}
                                              onChange={(event: any) => setUpdate(event)}/>
                            </Form.Group>
                        </Col>
                        <Col>
                            <Form.Group controlId={CELLPHONE}>
                                <Form.Text className="text-muted">{props.idiom.profile.cellphone}</Form.Text>
                                <Form.Control type="text" placeholder={user.cellPhone}
                                              onChange={(event: any) => setUpdate(event)}/>
                            </Form.Group>
                        </Col>
                    </Form.Group>
                    <Form.Group controlId={CITY}>
                        <Form.Text className="text-muted">{props.idiom.profile.city}</Form.Text>
                        <Form.Control type="text" placeholder={user.city}
                                      onChange={(event: any) => setUpdate(event)}/>
                    </Form.Group>
                    <Form.Group controlId={DISTRICT}>
                        <Form.Text className="text-muted">{props.idiom.profile.district}</Form.Text>
                        <Form.Control type="text" placeholder={user.district}
                                      onChange={(event: any) => setUpdate(event)}/>
                    </Form.Group>
                    <Form.Group controlId={ADDRESS}>
                        <Form.Text className="text-muted">{props.idiom.profile.address}</Form.Text>
                        <Form.Control type="text" placeholder={user.address}
                                      onChange={(event: any) => setUpdate(event)}/>
                    </Form.Group>
                    <Dialog open={passChange} onClose={() => close(false)}>
                        <DialogTitle>Change Password</DialogTitle>
                        <DialogContent>
                            <Form.Group controlId={OLD_PASSWORD}>
                                <Form.Text className="text-muted">{props.idiom.profile.oldPass}</Form.Text>
                                <Form.Control type="password" placeholder=''
                                              onChange={(event: any) => setNewPassword({
                                                  ...newPassword,
                                                  old: event.target.value
                                              })}/>
                            </Form.Group>
                            <Form.Group controlId={PASSWORD}>
                                <Form.Text className="text-muted">{props.idiom.profile.password}</Form.Text>
                                <Form.Control type="password" placeholder=''
                                              onChange={(event: any) => setPwd(event)}/>
                                <Form.Control.Feedback type="invalid">{feedback.pwd}</Form.Control.Feedback>
                                <Form.Control.Feedback type="valid">!!!!!!</Form.Control.Feedback>
                            </Form.Group>
                            <Form.Group controlId={PASS_CONFIRM}>
                                <Form.Text className="text-muted">{props.idiom.profile.confirmation}</Form.Text>
                                <Form.Control type="password" placeholder=''
                                              onChange={(event: any) => setConfirm(event)}/>
                            </Form.Group>
                        </DialogContent>
                        <DialogActions>
                            <Button variant="contained" color="primary"
                                    disabled={newPassword.old === '' || newPassword.pwd === '' || feedback.confirm !== ' '}
                                    onClick={() => close(true)}>{props.idiom.profile.save}</Button>
                            <Button variant="contained" color="primary"
                                    onClick={() => close(false)}>{props.idiom.profile.cancel}</Button>
                        </DialogActions>
                    </Dialog>
                    <div className='update-button'>
                        <Button onClick={update}>{props.idiom.profile.saveChange}</Button>
                    </div>
                </div>
            </div>
            <AutoSnackbar callback={snackbarCallbackFunction} {...snackbar}/>
        </div>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Profile));
