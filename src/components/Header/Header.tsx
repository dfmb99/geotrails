import React, {FC, useCallback, useEffect, useRef, useState} from 'react';
import './Header.css'
import {
    Button, ClickAwayListener,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle, Grow, Menu, MenuItem, Paper, Popper, Select,
    TextField, Tooltip
} from "@material-ui/core";
import {RouteComponentProps, withRouter} from "react-router";
import AutoSnackbar, {AutoSnackbarProps} from "../../utils/AutoSnackbar";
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

interface IProps extends RouteComponentProps<any>, StoreProps {
}

export interface IIdiom {
    id: string
    open: boolean
}

function usePrevious(value: any) {
    const ref = useRef()
    useEffect(() => {
        ref.current = value
    })
    return ref.current
}

const Header: FC<IProps> = (props) => {
    let langMenuRef = React.useRef<any | null>(null);

    const [idiom, setIdiom] = useState<IIdiom>({id:'pt', open:false});
    const [openRegister, setOpenRegister] = useState<boolean>(false)
    const [openLogin, setOpenLogin] = useState<boolean>(false)
    const [openSide, setOpenSide] = useState<boolean>(false)
    const [forgot, setForgot] = useState<boolean>(false)
    const [username, setUsername] = useState<string>('')
    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })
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
    }

    const registerCallbackFunction = useCallback(
        (callbackInfo: any) => {
                if(callbackInfo === "done")
                    setSnackbar({...snackbar, open: true, type: "success", message: props.idiom.header.regSuccess})
                else if (callbackInfo === "409")
                    setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.exists})
                else if (callbackInfo === "400")
                    setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.notFilled})
            setOpenRegister(false)
        }, []
    )

    const loginHandler = () => {
        setOpenLogin(true)
    }

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, open: false})
        }, [snackbar]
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
        (callbackInfo: any) => {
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
                            role: parsedToken.role
                        })
                        localStorage.setItem("token", callbackInfo)
                        localStorage.setItem("user", parsedToken.username)
                        localStorage.setItem("role", parsedToken.role)
                        setSnackbar({...snackbar, open: true, type: "success", message: props.idiom.header.loggedIn})
                    } else if (callbackInfo === "400") {
                        setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.notFilled})
                    } else if (callbackInfo === "403") {
                        setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.wrongPassword})
                    } else if (callbackInfo === "404") {
                        setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.notExists})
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
                    setSnackbar({...snackbar, open: true, type: "info", message: props.idiom.header.mailSent})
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

    return (
        <React.Fragment>
            <header className='header-wrapper'>
                <div className='sidenav'>
                    <MdMenu onClick={showSideNav} style={{'cursor': 'pointer'}}></MdMenu>
                </div>
                <img  className='logo' src={Logotipo}/>

                <div className='header-text'
                     onClick={() => home(GeneralServices.paths.home)}>{props.idiom.header.title}
                </div>

                <Select onChange={(event: any) => idiomHandler(event)} value={props.idiom.idiom}>
                    <MenuItem value='pt'>PT</MenuItem>
                    <MenuItem value='en'>EN</MenuItem>
                </Select>

                {props.isLogged ?
                    <div className='buttons-wrapper'>
                      <span onClick={() => home(GeneralServices.paths.profile)}>
                          {props.user}
                      </span>
                    </div>
                    :
                    <div className='buttons-wrapper'>
                        <Button onClick={loginHandler}>{props.idiom.header.login}</Button>
                        <Button onClick={registerHandler}>{props.idiom.header.register}</Button>
                    </div>
                }

            </header>
            <Login opened={openLogin} callback={loginCallbackFunction}/>
            <Register opened={openRegister} callback={registerCallbackFunction}/>
            <AutoSnackbar {...snackbar} callback={snackbarCallbackFunction}/>
            <Sidenav history={props.history} location={props.location} match={props.match}
                     callback={sidenavCallbackFunction} open={openSide}/>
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
        </ React.Fragment>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Header))
