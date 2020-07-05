import React, {CSSProperties, FC, useCallback, useEffect, useRef, useState} from 'react';
import './Header.css'
import {
    Button, ClickAwayListener,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle, Grow,
    MenuItem, Paper, Popper,
    Select,
    TextField
} from "@material-ui/core";
import {RouteComponentProps, withRouter} from "react-router";
import AutoSnackbar from "../../utils/AutoSnackbar";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import jwt_decode from 'jwt-decode';
import Login from "./Login/Login";
import Register from "./Register/Register";
import {MdMenu} from 'react-icons/md'
import Sidenav from "./Sidenav/Sidenav";
import {changeIdiom, validateAuthentication} from "../../App";
import GeneralServices from '../../services/GeneralServices.json'
import {connect} from "react-redux";
import Logotipo from "../../assets/Logotipo.svg"
import {resetPassword} from "../../http/http";
import Notifications from "./Notifications/Notifications";

interface IProps extends RouteComponentProps<any>, StoreProps {
}

function usePrevious(value: any) {
    const ref = useRef()
    useEffect(() => {
        ref.current = value
    })
    return ref.current
}

const injectProfileMenuBackgroundStyle: CSSProperties = {
    'backgroundColor': 'rgba(255, 255, 255, 0.897)',
}

const Header: FC<IProps> = (props) => {

    let notifsRef : any = useRef(null)

    const [openRegister, setOpenRegister] = useState<boolean>(false)
    const [openLogin, setOpenLogin] = useState<boolean>(false)
    const [openSide, setOpenSide] = useState<boolean>(false)
    const [forgot, setForgot] = useState<boolean>(false)
    const [username, setUsername] = useState<string>('')
    const [openNotifs, setOpenNotifs] = useState<boolean>(false)
    const prev = usePrevious(props.isLogged)

    useEffect(() => {
        if (props.location.pathname !== GeneralServices.paths.home) {
            validateAuthentication(props.location.pathname, props.isLogged, props.role,
                () => {
                    if (!localStorage.getItem("token") && prev === props.isLogged)
                        props.history.push(GeneralServices.paths.home)
                    if (prev === props.isLogged)
                        setOpenLogin(true)
                }, () => {
                    props.history.push(GeneralServices.paths.home)
                })
        }
    }, [props.isLogged, props.location.pathname, props.role])

    useEffect(() => {
        window.addEventListener('scroll', () => {
            if (openSide) setOpenSide(false)
        })
    }, [openSide])


    const registerHandler = () => {
        setOpenRegister(true)
        setOpenLogin(false)
    }

    const registerCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo === "done") {
                props.setFeedback({isOpen: true, type: "success", message: props.idiom.header.regSuccess})
                setOpenRegister(false)
            }
            else if (callbackInfo === "409") {
                props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.exists})
                setOpenRegister(true)
            }else if (callbackInfo === "400") {
                props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.notFilled})
                setOpenRegister(true)
            }
        }, []
    )

    const loginHandler = () => {
        setOpenLogin(true)
        setOpenRegister(false)
    }

    const snackbarCallbackFunction = useCallback(
        () => {
            props.resetFeedback()
        }, [props.resetFeedback]
    )

    const showSideNav = () => {
        setOpenSide(true)
    }

    const sidenavCallbackFunction = useCallback(
        () => {
            setOpenSide(false)
        }, []
    )

    const loginCallbackFunction = useCallback(
        (callbackInfo: any, data : string) => {
            if (callbackInfo === 'forgot') {
                setOpenLogin(false)
                setForgot(true)
            } else {
                if (callbackInfo) {
                    if (callbackInfo.includes('Bearer')) {
                        setOpenRegister(false)
                        setOpenLogin(false)
                        const parsedToken: any = jwt_decode(callbackInfo)
                        props.login({
                            token: callbackInfo,
                            user: parsedToken.username,
                            role: parsedToken.role,
                            profilePic : data
                        })
                        localStorage.setItem("token", callbackInfo)
                        localStorage.setItem("user", parsedToken.username)
                        localStorage.setItem("role", parsedToken.role)
                        localStorage.setItem("profilePic",data)
                        props.setFeedback({isOpen: true, type: "success", message: props.idiom.header.loggedIn})
                    } else if (callbackInfo === "400") {
                        props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.notFilled})
                        setOpenLogin(true)
                    } else if (callbackInfo === "403") {
                        props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.wrongPassword})
                        setOpenLogin(true)
                    } else if (callbackInfo === "404") {
                        props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.notExists})
                        setOpenLogin(true)
                    }
                } else {
                    setOpenLogin(false)
                }
            }
        }, []
    )

    const home = (path: string) => {
        props.history.push(path)
    }

    const didntForget = (didntForget: boolean) => {
        if (!didntForget) {
            resetPassword(username).then(
                response => {
                    props.setFeedback({isOpen: true, type: "info", message: props.idiom.header.mailSent})
                },
                err => {
                    alert(err.code)
                }
            )
        }
        setUsername('')
        setForgot(false)
    }

    const idiomHandler = (event: any) => {
        props.setIdiom(changeIdiom(event.target.value));
    }

    const closeNotifs = (event: React.MouseEvent<EventTarget>) => {
        if (notifsRef.current && notifsRef.current.contains(event.target as HTMLElement)) {
            return;
        }
        setOpenNotifs(false)
    }

    return (
        <React.Fragment>
            <header className='header-wrapper'>
                <div className='sidenav'>
                    <MdMenu onClick={showSideNav} style={{'cursor': 'pointer'}}></MdMenu>
                </div>
                <img className='logo' src={Logotipo}/>

                <div className='header-text'
                     onClick={() => home(GeneralServices.paths.home)}>{props.idiom.header.title}
                </div>

                <Select onChange={(event: any) => idiomHandler(event)} value={props.idiom.idiom}>
                    <MenuItem value='pt'>PT</MenuItem>
                    <MenuItem value='en'>EN</MenuItem>
                </Select>

                {props.isLogged ?
                    <div className='buttons-wrapper'>
                      <p ref={notifsRef} onClick={() => /*home(GeneralServices.paths.profile)*/ setOpenNotifs(true)}>
                          {props.user}
                      </p>
                    </div>
                    :
                    <div className='regLog-buttons-wrapper'>
                        <Button style={{outline: 'none'}} onClick={loginHandler}>{props.idiom.header.login}</Button>
                        <Button style={{outline: 'none'}} onClick={registerHandler}>{props.idiom.header.register}</Button>
                    </div>
                }
            </header>
            <Login opened={openLogin} callback={loginCallbackFunction}/>
            <Register opened={openRegister} callback={registerCallbackFunction}/>
            <AutoSnackbar {...props.feedback} callback={snackbarCallbackFunction}/>
            <Sidenav callback={sidenavCallbackFunction} open={openSide} {...props}/>
            <Dialog open={forgot} onClose={() => didntForget(true)}>
                <DialogTitle>{props.idiom.header.forgotEmail}</DialogTitle>
                <DialogContent>
                    <div dangerouslySetInnerHTML={{__html: props.idiom.header.forgotContent}}/>
                    <TextField autoFocus margin="dense" label={props.idiom.header.user} type="text" fullWidth
                               onChange={(event: any) => setUsername(event.currentTarget.value as string)}/>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => didntForget(false)}
                            color="primary">{props.idiom.header.forgotConfirm}</Button>
                    <Button onClick={() => didntForget(true)} color="primary"
                            autoFocus>{props.idiom.header.forgotCancel}</Button>
                </DialogActions>
            </Dialog>
            <Popper style={{'zIndex': 1000, 'marginTop': '3.2em', 'marginLeft': '-0.5em' }} anchorEl={notifsRef.current}
                    open={openNotifs} transition disablePortal>
                {({ TransitionProps, placement }: any) => (
                    <Grow {...TransitionProps} style={{ transformOrigin: placement === 'bottom' ? 'center top' : 'center bottom' }}>
                        <Paper style={injectProfileMenuBackgroundStyle}>
                            <ClickAwayListener onClickAway={closeNotifs}>
                                <Notifications {...props}/>
                            </ClickAwayListener>
                        </Paper>
                    </Grow>
                )}
            </Popper>
        </ React.Fragment>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Header))
