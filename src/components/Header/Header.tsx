import React, {FC, useCallback, useEffect, useRef, useState} from 'react';
import './Header.css'
import {connect} from "react-redux";
import {Button} from "@material-ui/core";
import {RouteComponentProps, withRouter} from "react-router";
import AutoSnackbar, {AutoSnackbarProps} from "../utils/AutoSnackbar";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import jwt_decode from 'jwt-decode';
import Login from "./Login/Login";
import Register from "./Register/Register";
import {MdMenu} from 'react-icons/md'
import Sidenav from "./Sidenav/Sidenav";

interface IProps extends RouteComponentProps<any>, StoreProps {
}
function usePrevious(value: any) {
    const ref = useRef()
    useEffect(() => {
        ref.current = value
    })
    return ref.current
}

const Header: FC<IProps> = (props) => {
    const [openRegister, setOpenRegister] = useState<boolean>(false)
    const [openLogin, setOpenLogin] = useState<boolean>(false)
    const [openSide, setOpenSide] = useState<boolean>(false)
    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })


    const prev = usePrevious(props.isLogged)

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
            doSession(callbackInfo)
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

    const doSession = (token: string) => {
        console.log(token);
        if (token) {
            if (token.includes('Bearer')) {
                setOpenRegister(false)
                setOpenLogin(false)
                const parsedToken: any = jwt_decode(token)
                props.login({
                    token: token,
                    user: parsedToken.username,
                    role: parsedToken.role
                })

                localStorage.setItem("token", token)
                localStorage.setItem("user", parsedToken.username)
                localStorage.setItem("role", parsedToken.role)
                setSnackbar({...snackbar, open: true, type: "success", message: props.idiom.header.loggedIn})
            } else if (token === "422") {
                setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.wrongPassword})
            } else if (token === "409") {
                setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.alreadyExistsName})
            } else if (token === "404") {
                setSnackbar({...snackbar, open: true, type: "error", message: props.idiom.header.notExist})
            }
        } else {
            setOpenRegister(false)
            setOpenLogin(false)
        }
    }
    const loginCallbackFunction = useCallback(
        (callbackInfo: any) => {
            doSession(callbackInfo)
        }, []
    )

    return (

      <React.Fragment>
          <header className='header-wrapper'>
              <div className='sidenav'>
            <MdMenu onClick={showSideNav} style={{'cursor': 'pointer'}}></MdMenu>
              </div>
            <div className='header-text'>{props.idiom.header.title}</div>
              <div className='buttons-wrapper'>
                  <Button onClick={loginHandler}>{props.idiom.header.login}</Button>
                  <Button onClick={registerHandler}>{props.idiom.header.register}</Button>
              </div>
         </header>
          <Login opened={openLogin} callback={loginCallbackFunction}/>
          <Register opened={openRegister} callback={registerCallbackFunction}/>
          <AutoSnackbar {...snackbar} callback={snackbarCallbackFunction}/>
          <Sidenav history={props.history} location={props.location} match={props.match} callback={sidenavCallbackFunction} open={openSide}/>
      </ React.Fragment >
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Header))
