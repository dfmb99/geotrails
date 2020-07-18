import React, {FC, useCallback, useEffect, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import AutoSnackbar, {AutoSnackbarProps} from "../../utils/AutoSnackbar";
import {Col, Form, InputGroup} from 'react-bootstrap';
import {MailUpdate, PasswordChanger, User} from "../../http/httpTypes";
import {PasswordChecker} from "../../utils/PasswordChecker";
import {
    deleteProfilePic,
    deleteUser,
    getUser,
    logoutUser,
    setPassword,
    setProfilePic,
    updateUser,
    updateEmail
} from "../../http/http";
import {
    Avatar,
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogContentText,
    DialogTitle,
    List,
    ListItem
} from "@material-ui/core";
import {connect} from "react-redux";
import {MdAccountBox} from "react-icons/md";
import './Profile.css'
import VisibilityOffIcon from "@material-ui/icons/VisibilityOff";
import VisibilityOutlinedIcon from "@material-ui/icons/VisibilityOutlined";
import AreYouSure from "../../utils/AreYouSure";


interface IProps extends RouteComponentProps<any>, StoreProps {
}

interface IFormError {
    old: string;
    pwd: string;
    confirm: string;
    mail: string
}
interface IFormValid {
    old:boolean
    pwd: boolean;
    confirm: boolean;
}
interface IFormFocus {
    old:boolean;
    pwd: boolean;
    confirm: boolean;
}
interface IShowDate {
    type: string
}

interface IShowPassword {
    type: string
    icon: any
}
 interface UpdateDialog {
    validMail:string
     mailValid: boolean
     open: boolean
 }



const Profile: FC<IProps> = (props) => {

    const EMAIL = "email"
    const NAME = "name"
    const CITY = "city"
    const COUNTRY = "district"
    const ADDRESS = "address"
    const PHONE = "phone"
    const CELLPHONE = "cellphone"
    const PASSWORD = "password"
    const OLD_PASSWORD = "old_password"
    const PASS_CONFIRM = "confirmation"
    const DATEOFBIRTH = "dateOfBirth"
    const checker = new PasswordChecker(6)
    const [user, setUser]= useState<User>({
        username: '',
        name: '',
        email: '',
        password: '',
        phone: '',
        cellPhone: '',
        city: '',
        country: '',
        address: '',
        dateOfBirth: '',
        photo: '',
        start:'',
        role: 0
    })

    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        isOpen: false,
        type: "success",
        message: ''
    })

    const countries = require('./../../assets/countries.json')
    const [isTimeout, setIsTimeout] = useState<boolean>(false)
    const [passChange, setPassChange] = useState<boolean>(false)
    const [newPassword, setNewPassword] = useState<PasswordChanger>({username: '', old: '', pwd: ''})
    const [newPic, setNewPic] = useState<boolean>(false)
    const [updateMail, setUpdateMail] = useState<UpdateDialog>({mailValid: false, validMail: '', open: false })
    const [feedback, setFeedback] = useState<IFormError>({old: ' ', pwd: ' ', confirm: '  ', mail: ' '})
    const [passValid, setPassValid] = useState<IFormValid>({old: false, pwd: false, confirm: false})
    const [passFocus, setPassFocus] = useState<IFormFocus>({old: false, pwd: false, confirm: false})
    const [date, setDate] = useState<IShowDate>({type:'date'})
    const [showPassword, setShowPassword] = useState<IShowPassword>({ type: 'password', icon: <VisibilityOffIcon /> })
    const [sureDialog, setSureDialog] = useState<boolean>(false)
    const [mail, setMail] = useState<MailUpdate>({email:'', username:''})
    const [youSure, setYouSure] = useState<boolean>(false)

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, isOpen: false})
        }, [snackbar]
    )

    useEffect(() => {
        if (props.token !== '')
            getUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setUser(response.data)

                    if(response.data.dateOfBirth === "" || response.data.dateOfBirth === undefined) {
                        setDate({type: 'date'});
                    }
                    else if(response.data.dateOfBirth.toString().length > 0)
                        setDate({type:'text'});
                },
                err => {

                }
            )
    }, [props.token, props.user])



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
            case COUNTRY:
                setUser({...user, country: value})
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
            case DATEOFBIRTH:
                setUser({...user, dateOfBirth: value.toString()})
        }
    }

    const logout = () => {
        logoutUser(props.token, props.idiom.idiom).then(
            response => {
                props.setFeedback({isOpen: true, type: "success", message: props.idiom.profile.retHome})
                //setSnackbar({...snackbar, isOpen: true, type: "success", message: "success"})
                localStorage.clear()
                props.logout()
                props.history.push('/')
            },
            err => {
                localStorage.clear()
                props.logout()
                props.history.push('/')
                setSnackbar({...snackbar, isOpen: true, type: "warning", message: "Sessão expirada"})
            }
        )
    }

    const delHandler = () => {
        setYouSure(true)
    }

    const update = () => {
        setIsTimeout(true)
        setTimeout(() => setIsTimeout(false), 5000)
        if (props.token !== '')
            updateUser(props.token, user, props.idiom.idiom).then(
                response => {
                    setUser(response.data)
                    setSnackbar({...snackbar, isOpen: true, type: "success", message: props.idiom.profile.edited})
                }
            )
    }


    const setConfirm = (event: any) => {
        let fieldValidationErrors = feedback;
        let pwd = event.target.value as string
        if (pwd !== newPassword.pwd) {
            setPassFocus({...passFocus, confirm: true})
            setPassValid({...passValid, confirm: false})
            fieldValidationErrors.confirm = props.idiom.profile.badConfirm
            setFeedback({...feedback, confirm: props.idiom.profile.badConfirm})
        } else {
            setFeedback({...feedback, confirm: ' '})
            setPassFocus({...passFocus, confirm: false})
            setPassValid({...passValid, confirm: true})
        }
    }

    const setPwd = (event: any) => {
        let fieldValidationErrors = feedback;
        let pwd = event.target.value as string
        let res = checker.evaluate(pwd).valueOf()
        setFeedback({...feedback, pwd: props.idiom.passEval[res]})
        fieldValidationErrors.pwd = props.idiom.passEval[res];
        if (res >= 4) {
            setNewPassword({...newPassword, pwd: pwd, username: user.username})
            setPassFocus({...passFocus, pwd: false})
            setPassValid({...passValid, pwd: true})
        } else {
            setNewPassword({...newPassword, pwd: ''})
            setPassFocus({...passFocus, pwd: true})
            setPassValid({...passValid, pwd: false})
        }
    }

    const showPasswordHandler = () => {
        if (showPassword.type === 'password') {
            setShowPassword({ type: 'text', icon: <VisibilityOutlinedIcon /> })
        } else {
            setShowPassword({ type: 'password', icon: <VisibilityOffIcon /> })
        }
    }


    const close = (feedback: boolean) => {
        if (feedback && props.token !== '') {
            setPassword(props.token, newPassword, props.idiom.idiom).then(
                response => {
                    setSnackbar({...snackbar, type: "success", isOpen: true, message: props.idiom.profile.changed})
                },
                err => {
                    if (err.status === 403)
                        setSnackbar({...snackbar, type: "error", isOpen: true, message: props.idiom.profile.wrongpwd})
                }
            )
        }
        // reset
        setFeedback({old: '',pwd: ' ', confirm: ' ', mail: ' '})
        setPassFocus({old: false, pwd: false, confirm: false})
        setPassValid({old: false, pwd: false, confirm: false})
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
        if (props.token !== '')
            setProfilePic(props.token, props.user, data, props.idiom.idiom).then(
                response => {
                    setUser({...user, photo: response.data})
                    setSnackbar({...snackbar, type: "success", isOpen: true, message: props.idiom.profile.changed})
                    setNewPic(false)
                    props.setProfilePic(response.data)
                    window.location.reload()
                },
                err => {
                    setSnackbar({...snackbar, type: "error", isOpen: true, message: props.idiom.profile.error})
                }
            )
    }

    const deletePic = (event: any) => {
        if (props.token !== '')
            deleteProfilePic(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setUser({...user, photo: ''})
                    setSnackbar({...snackbar, type: "success", isOpen: true, message: props.idiom.profile.changed})
                    setNewPic(false)
                },
                err => {
                    setSnackbar({...snackbar, type: "error", isOpen: true, message: props.idiom.profile.error})
                })
    }

    const updateMailCheck = (event: any) => {
        let fieldValidationErrors = feedback;
        let mail = event.target.value as string

        const emailRegex = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;

        if (mail.match(emailRegex) !== null) {
            setUpdateMail({...updateMail, mailValid: true, validMail: mail})
            setFeedback({...feedback, mail: ""})
            fieldValidationErrors.mail = "";
        }

        else {
            setUpdateMail({...updateMail, mailValid: false})
            setFeedback({...feedback, mail: props.idiom.profile.invalidMail})
            fieldValidationErrors.mail = props.idiom.profile.invalidMail;
        }
    }

    const closeMailDialog = (feedback: boolean) => {
        if(feedback && props.token !== '')
            setMail({email:updateMail.validMail, username: props.user })
            updateEmail(props.token, mail, props.idiom.idiom).then(
                response => {
                    setSnackbar({...snackbar, type: "success", isOpen: true, message: props.idiom.profile.changed})
                },
                err => {
                    setSnackbar({...snackbar, type: "error", isOpen: true, message: props.idiom.profile.error})
                }
            )
    // reset
        setUpdateMail({mailValid:false, validMail: '', open: false})
        setSureDialog(false)

    }

    const sureDialogHandler = () =>{
        setSureDialog(true)
        setUpdateMail({...updateMail, open:false})
    }

    const sureCallbackFunction = useCallback(
        (sure: boolean) => {
            setYouSure(false)
            if (props.token !== '' && sure)
                deleteUser(props.token, props.user, props.idiom.idiom).then(
                    response => {
                        setSnackbar({...snackbar, isOpen: true, type: "success", message: props.idiom.profile.deleted})
                        localStorage.clear()
                        props.logout()
                        props.history.push('/')
                    }
                )
        }, [props.token]
    )

    return (
        <div className='my-profile-wrapper'>
            <div>
                <div className="profile-menu-wrapper">
                    <div className='welcome-text'>{user.username} </div>

                    <Avatar  className='profile-icon' src={user.photo}/>

                    <List>
                        <div className='profile-menu'>
                            <ListItem button onClick={picHandler}>
                                <span className='buttons-text'>{props.idiom.profile.changePic}</span>
                            </ListItem>

                            {newPic ?
                                <div className="custom-file">
                                    <>
                                        <input type="file" accept = "image/*" className="custom-file-input" id="customFile"
                                               onChange={(event: any) => changePic(event)}/>
                                        <label className="custom-file-label">{props.idiom.profile.choosePic}</label>
                                        <ListItem button onClick={(event: any) => deletePic(event)}>
                                            <span className='buttons-text-deletePic'>{props.idiom.profile.deletePic}</span>
                                        </ListItem>
                                    </>
                                </div>
                                : null}

                            <ListItem button onClick={() => setPassChange(true)}>
                                <span className='buttons-text'>{props.idiom.profile.changePass}</span>
                            </ListItem>
                            <ListItem button onClick={() => setUpdateMail({...updateMail, open: true})}>
                                <span className='buttons-text'>{props.idiom.profile.changeMail}</span>
                            </ListItem>
                            <ListItem button onClick={logout}>
                                <span className='buttons-text'>{props.idiom.profile.logout}</span>
                            </ListItem>
                            <ListItem button onClick={delHandler}>
                                <span className='buttons-text'>{props.idiom.profile.delete}</span>
                            </ListItem>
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
                    <Form.Group controlId={COUNTRY}>
                        <Form.Text className="text-muted">{props.idiom.profile.country}</Form.Text>
                        <Form.Control as="select"
                                      onChange={(event: any) => setUpdate(event)}>
                            <option disabled selected>{user.country}</option>
                            {Object.keys(countries).map((k) => (
                                <option>{k}</option>
                            ))}
                        </Form.Control>
                    </Form.Group>
                    <Form.Group controlId={CITY}>
                        <Form.Text className="text-muted">{props.idiom.profile.city}</Form.Text>
                        <Form.Control as="select" disabled={user.country === undefined}
                                      onChange={(event: any) => setUpdate(event)}>
                            {user.country !== undefined && user.country !== '' && countries[user.country].map((v: string) => (
                                <option>{v}</option>
                            ))}
                        </Form.Control>
                    </Form.Group>
                    <Form.Group controlId={ADDRESS}>
                        <Form.Text className="text-muted">{props.idiom.profile.address}</Form.Text>
                        <Form.Control type="text"
                                      onChange={(event: any) => setUpdate(event)}>
                        </Form.Control>
                    </Form.Group>
                    <Form.Group controlId={DATEOFBIRTH}>
                        <Form.Text className="text-muted">{props.idiom.profile.dateOfBirth}</Form.Text>
                        <Form.Control type={date.type} placeholder={user.dateOfBirth}
                                      onChange={(event: any) => setUpdate(event)}/>
                    </Form.Group>
                    <Dialog open={sureDialog} keepMounted>
                        <DialogTitle>{props.idiom.profile.areYouSure}</DialogTitle>
                        <DialogContent>
                            <DialogContentText>{props.idiom.profile.areYouSureText}</DialogContentText>
                        </DialogContent>
                        <DialogActions>
                            <Button variant="contained" color="secondary"
                                    onClick={() => closeMailDialog(true)}>{props.idiom.profile.yes}</Button>
                            <Button variant="contained" color="primary"
                                    onClick={() => closeMailDialog(false)}>{props.idiom.profile.cancel}</Button>
                        </DialogActions>
                    </Dialog>

                    <Dialog open={updateMail.open}  keepMounted onClose={() => closeMailDialog(false)}>
                        <DialogTitle>{props.idiom.profile.changeMail}</DialogTitle>
                        <DialogContent>
                            <Form.Group controlId={EMAIL}>
                                <Form.Text className='text-muted'>{props.idiom.profile.email}</Form.Text>
                                <Form.Control type='text' placeholder={props.idiom.profile.email}
                                              onChange={(event:any) => updateMailCheck(event)}
                                              isValid={updateMail.mailValid}
                                              isInvalid={!updateMail.mailValid}/>
                                <Form.Control.Feedback type="invalid">{feedback.mail}</Form.Control.Feedback>
                                <Form.Control.Feedback type="valid">{feedback.mail}</Form.Control.Feedback>
                            </Form.Group>
                        </DialogContent>
                        <DialogActions>
                            <Button variant="contained" color="primary"
                                    disabled={updateMail.validMail === '' || !updateMail.mailValid}
                                    onClick={sureDialogHandler}>{props.idiom.profile.save}</Button>
                            <Button variant="contained" color="primary"
                                    onClick={() => closeMailDialog(false)}>{props.idiom.profile.cancel}</Button>
                        </DialogActions>
                    </Dialog>

                    <Dialog open={passChange} onClose={() => close(false)}>
                        <DialogTitle>{props.idiom.profile.changePass}</DialogTitle>
                        <DialogContent>
                            <Form.Group controlId={OLD_PASSWORD}>
                                <Form.Text className="text-muted">{props.idiom.profile.oldPass}</Form.Text>
                                <Form.Control type={showPassword.type} placeholder=''
                                              onChange={(event: any) =>  setNewPassword(
                                                  {...newPassword, old: event.target.value})}
                                              isValid={passValid.old}
                                              isInvalid={passFocus.old && !passValid.old}/>
                                <Form.Control.Feedback type="invalid">{feedback.old}</Form.Control.Feedback>
                                <Form.Control.Feedback type="valid">{feedback.old}</Form.Control.Feedback>
                            </Form.Group>
                            <Form.Group controlId={PASSWORD}>
                                <Form.Text className="text-muted">{props.idiom.profile.password}</Form.Text>
                                <Form.Control type={showPassword.type} placeholder=''
                                              onChange={(event: any) => setPwd(event)}
                                              isValid={passValid.pwd}
                                              isInvalid={passFocus.pwd && !passValid.pwd}/>
                                <Form.Control.Feedback type="invalid">{feedback.pwd}</Form.Control.Feedback>
                                <Form.Control.Feedback type="valid">{feedback.pwd}</Form.Control.Feedback>
                            </Form.Group>
                            <Form.Group controlId={PASS_CONFIRM}>
                                <Form.Text className="text-muted">{props.idiom.profile.confirmation}</Form.Text>
                                <Form.Control type={showPassword.type} placeholder=''
                                              onChange={(event: any) => setConfirm(event)}
                                              isValid={passValid.confirm}
                                              isInvalid={passFocus.confirm && !passValid.confirm}/>

                                <Form.Control.Feedback type="invalid">{feedback.confirm}</Form.Control.Feedback>
                                <Form.Control.Feedback type="valid">{feedback.confirm}</Form.Control.Feedback>
                            </Form.Group>
                        </DialogContent>
                        <DialogActions>

                            <InputGroup.Text style={{'backgroundColor': 'transparent', 'cursor': 'pointer',  'border': 'none' }}
                                             onClick={showPasswordHandler}> {showPassword.icon}</InputGroup.Text>

                            <Button variant="contained" color="primary"
                                    disabled={newPassword.old === '' || newPassword.pwd === '' || feedback.confirm !== ' '}
                                    onClick={() => close(true)}>{props.idiom.profile.save}</Button>
                            <Button variant="contained" color="primary"
                                    onClick={() => close(false)}>{props.idiom.profile.cancel}</Button>
                        </DialogActions>
                    </Dialog>
                    <div className='update-buttons-wrapper'>
                        <Button className='update-button' onClick={() => props.history.push('/profile/preferences')}>{props.idiom.profile.settings}</Button>
                        <Button className='update-button' onClick={() => props.history.push('/reports')}>{props.idiom.profile.reports}</Button>
                        <Button className='update-button' onClick={() => props.history.push('/report')}>{props.idiom.profile.report}</Button>
                        <Button className='update-button' onClick={update}>{props.idiom.profile.saveChange}</Button>
                    </div>
                </div>
            </div>
            <AutoSnackbar callback={snackbarCallbackFunction} {...snackbar}/>
            <AreYouSure open={youSure} message={props.idiom.sure.message} yes={props.idiom.sure.yes}
                        no={props.idiom.sure.no} callback={sureCallbackFunction}/>
        </div>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Profile));
