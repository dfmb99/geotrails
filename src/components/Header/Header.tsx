import React, {CSSProperties, FC, useCallback, useEffect, useRef, useState} from 'react';
import './Header.css'
import {
    Badge,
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
import {deleteNotification, getNotifications, getReasons, resetPassword} from "../../http/http";
import {NotificationData, Sentiments} from "../../http/httpTypes";
import {IoIosNotificationsOutline} from "react-icons/all";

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

    let notifsRef: any = useRef(null)
    const [openRegister, setOpenRegister] = useState<boolean>(false)
    const [openLogin, setOpenLogin] = useState<boolean>(false)
    const [openSide, setOpenSide] = useState<boolean>(false)
    const [forgot, setForgot] = useState<boolean>(false)
    const [username, setUsername] = useState<string>('')
    const [openNotifs, setOpenNotifs] = useState<boolean>(false)
    const [showNotifs, setShowNotifs] = useState<boolean>(false)
    const [banned, setBanned] = useState<boolean>(false)
    const [notifs, setNotifs] = useState<NotificationData[]>([])
    const [reasons, setReasons] = useState<Sentiments | undefined>(undefined)
    let prev = usePrevious(props.isLogged)

    useEffect(() => {
        if (props.location.pathname === GeneralServices.paths.home && props.token !== '')
            getNotifications(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setNotifs(response.data.content)
                }
            )
    }, [props.location.pathname, props.token, props.isLogged])

    useEffect(() => {
        if (notifs.length !== 0) {
            if ("Notification" in window)
                Notification.requestPermission()
            notifs.forEach((n) => {
                let options = {
                    body: toString(n.params) + props.idiom.header.types[n.type] + ' ' + n.target + '!' + props.idiom.header.click,
                    icon: 'https://storage.cloud.google.com/geotrails.appspot.com/system/logopng.png',
                    badge: 'https://storage.cloud.google.com/geotrails.appspot.com/system/logopng.png',
                    timestamp: n.eventTime
                }
                new Notification(props.idiom.header.typesTitles[n.type], options)
            })
        }
    }, [notifs])

    useEffect(() => {
        if (props.location.pathname !== GeneralServices.paths.home) {
            validateAuthentication(props.location.pathname, props.isLogged, props.role,
                () => {
                    if (!localStorage.getItem(GeneralServices.localStorage.token))
                        props.history.push(GeneralServices.paths.home)
                    if (!localStorage.getItem(GeneralServices.localStorage.token) && prev !== true)
                        setOpenLogin(true)
                }, () => {
                    props.history.push(GeneralServices.paths.home)
                    props.setFeedback({type: 'warning', isOpen: true, message: props.idiom.header.notAllowed})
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
            } else if (callbackInfo === "409") {
                props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.exists})
                setOpenRegister(true)
            } else if (callbackInfo === "400") {
                props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.notFilled})
                setOpenRegister(true)
            } else {
                setOpenRegister(false)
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
        (callbackInfo: any, data: string) => {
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
                            profilePic: data
                        })
                        localStorage.setItem("token", callbackInfo)
                        localStorage.setItem("user", parsedToken.username)
                        localStorage.setItem("role", parsedToken.role)
                        localStorage.setItem("profilePic", data)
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
                    } else if (callbackInfo === "418") {
                        setOpenLogin(false)
                        getReasons(data, props.idiom.idiom).then(
                            response => {
                                setReasons(response.data[0])
                            }
                        )
                        setBanned(true)
                    }else if (callbackInfo=== "409"){
                        setOpenLogin(false);
                        props.setFeedback({isOpen: true, type: "error", message: props.idiom.header.alreadyExists})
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

    const closeBanned = () => {
        setReasons(undefined)
        setBanned(false)
    }

    const didntForget = (didntForget: boolean) => {
        if (!didntForget) {
            resetPassword(username).then(
                response => {
                    props.setFeedback({isOpen: true, type: "info", message: props.idiom.header.mailSent})
                },
                err => {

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

    const openNotifications = () => {
        setOpenNotifs(!openNotifs)
        setShowNotifs(true)
    }

    const toString = (args: string[]): string => {
        if (args.length === 1)
            return args[0] + ' '
        if (args.length == 2)
            return args[0] + props.idiom.notifications.and + args[1] + ' '
        return args[0] + ', ' + args[1] + props.idiom.header.and + (args.length - 2) + props.idiom.header.others
    }

    const target = (n: NotificationData): string => {
        if (n.type === 0 || n.type === 2 || n.type === 4 || n.type === 5 || n.type === 3 || n.type === 6)
            return n.targetName as string
        return n.target
    }

    const deleteNotif = (index: number) => {
        deleteNotification(props.token, notifs[index].id, props.idiom.idiom).then(
            response => {
                setNotifs(notifs.filter((n, i) => i !== index))
            }
        )
    }

    const delAll = () => {
        let nots = notifs
        setNotifs([])
        for (let i = 0; i < nots.length; i++)
            deleteNotification(props.token, nots[i].id, props.idiom.idiom).then(
                response => {

                }
            )
    }

    const open = (n: NotificationData) => {
        switch (n.type) {
            case 0:
            case 2:
                props.history.push(GeneralServices.paths.map + '/' + n.target)
                break
            case 1:
                props.history.push(GeneralServices.paths.quizz + '/' + n.target)
                break
        }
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
                        <div>
                            <Badge style={{left: '-2vh'}} badgeContent={notifs.length} color="secondary" max={9}
                                   ref={notifsRef} onClick={() => openNotifications()} invisible={notifs.length === 0}>
                                <span className='icon-button-wrapper'><IoIosNotificationsOutline/></span>
                            </Badge>
                            <span onClick={() => home(GeneralServices.paths.profile)}>{props.user}</span>
                        </div>
                    </div>
                    :
                    <div className='regLog-buttons-wrapper'>
                        <Button style={{outline: 'none'}} onClick={loginHandler}>{props.idiom.header.login}</Button>
                        <Button style={{outline: 'none'}}
                                onClick={registerHandler}>{props.idiom.header.register}</Button>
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
            <Dialog open={banned} onClose={closeBanned} fullWidth maxWidth='md'>
                <DialogTitle>{props.idiom.header.banTitle}</DialogTitle>
                <DialogContent>
                    <p className='banned-p-style'>
                        <span className='banned-span-style'>{props.idiom.header.reason}</span>
                        {reasons?.cause}
                    </p>
                    <p className='occurrences-style'>{props.idiom.header.occurrences}</p>
                    {reasons?.occurrences.map((o) => (
                        <div style={{marginLeft: '2vmax'}}>
                            <span className='banned-p-style'>
                                <b>{props.idiom.header.date}</b>
                                {new Date(o.timestamp).toLocaleDateString()}
                                <b>{props.idiom.header.time}</b>
                                {new Date(o.timestamp).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}
                            </span>
                            <span className='banned-p-style'>
                                <b>{props.idiom.header.said}</b>
                                {o.text}
                            </span>
                            <p/>
                        </div>
                    ))}
                    <p className='banned-p-style'>
                        <span className='banned-span-style'>{props.idiom.header.decision}</span>
                        {reasons?.decision}
                    </p>
                </DialogContent>
            </Dialog>
            <Popper style={{'zIndex': 1000, 'marginTop': '2vh', 'marginLeft': '-0.5em'}} anchorEl={notifsRef.current}
                    open={openNotifs} transition disablePortal>
                {({TransitionProps, placement}: any) => (
                    <Grow {...TransitionProps}
                          style={{
                              transformOrigin: placement === 'bottom' ? 'center top' : 'center bottom',
                              borderRadius: '15px'
                          }}>
                        <Paper style={injectProfileMenuBackgroundStyle}>
                            <ClickAwayListener onClickAway={closeNotifs}>
                                <div className='notifs-wrapper'>
                                    <div className='del-all-wrapper'>
                                        <Button onClick={delAll} className='del-all-button'>
                                            {props.idiom.header.delAll}
                                        </Button>
                                    </div>
                                    {notifs.map((n, index) => (
                                        <>
                                            <div className='notif-wrapper' onClick={() => open(n)}>
                                                <span>
                                                    <b>{toString(n.params)}</b>
                                                    {props.idiom.header.types[n.type] + ' ' + target(n) + '!'}
                                                    <br/>{props.idiom.header.click}
                                                </span><br/>
                                            </div>
                                            <span className='timestamp-wrapper'>
                                                {new Date(n.eventTime).toLocaleString()}
                                            </span>
                                            <span className='delete-notif-wrapper' onClick={() => deleteNotif(index)}>
                                                {props.idiom.header.del}
                                            </span>
                                            <div className='divider-wrapper'/>
                                        </>
                                    ))}
                                    <p className='no-more-notifs-wrapper'>
                                        {notifs.length === 0 ? props.idiom.header.notAny : props.idiom.header.noMore}
                                    </p>
                                </div>
                            </ClickAwayListener>
                        </Paper>
                    </Grow>
                )}
            </Popper>
        </ React.Fragment>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Header))
