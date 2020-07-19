import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import './Homepage.css'
import {Animated} from 'react-animated-css'
import pegadasEspichel from "../../assets/pegadasEspichel.jpg"
import CaboSardao from "../../assets/CaboSardao.jpg"
import arrabida from "../../assets/arrabida.jpg"
import pedraParideira from "../../assets/pedraParideira.jpg"
import douro from "../../assets/douro.jpg"
import {
    FaCrown,
    IoIosArrowBack,
    IoIosArrowForward,
    MdKeyboardArrowLeft,
    MdKeyboardArrowRight,MdExpandLess, MdExpandMore, MdExplore
} from "react-icons/all";
import {getDailyPath, getUsersDir} from "../../http/http";
import {AllUsersOrder, Path, User} from "../../http/httpTypes";
import Badge from "@material-ui/core/Badge";
import {
    Avatar,
    Button,
    Card, CardActions,
    CardContent,
    CardHeader,
    CardMedia,
    Collapse, Dialog, DialogActions, DialogContent, DialogTitle,
    IconButton
} from "@material-ui/core";
import Logotipo from "../../assets/Logotipo.svg";
import GeneralServices from "../../services/GeneralServices.json";


export interface ISlides {
    indicator: boolean;
    interval: number;
    controls: boolean;
    fade: boolean;
    loop: boolean;
}


interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage: FC<IProps> = (props) => {

    const imgs = [arrabida, CaboSardao, pegadasEspichel, pedraParideira, douro]
    const [index, setIndex] = useState<number>(0)
    const [visible, setVisible] = useState<boolean>(true)
    const [selected, setSelected] = useState<number>(-1)
    const [id, setId] = useState<NodeJS.Timeout | null>(null)
    const [value, setValue] = useState<AllUsersOrder>( {by: '', value: '', order: 'score'})
    const [users, setUsers] = useState<User[]>( [])
    const [wallpaper, setWallpaper] = useState<string>('wallpaper-wrapper')
    const [daily, setDaily] = useState<Path>({
        id: 0, owner: '', title: "", topics: [],
        points: [], diff: 0, euclidean: 0, messages: [], riskZones: [], favourite: false,
        completed:[]
    })
    const [expanded, setExpanded] = useState<boolean>(false);
    const [dailyDialog, setDailyDialog] = useState<boolean>(false);
    const [openTop, setOpenTop] = useState<boolean>(false);
    const [cardPhoto, setCardPhoto] = useState<number>(0)

    const leftClick = () => {
        setSelected((index + imgs.length - 1) % imgs.length)
    }

    const rightClick = () => {
        setSelected((index + 1) % imgs.length)
    }

    const select = (index: number) => {
        setSelected(index)
    }

    useEffect(() => {
        if (props.token !== '') {
            //setWallpaper('session-wallpaper-wrapper')
            setDailyDialog(true)
            //setOpenTop(true)
        }
        else {
            //setWallpaper('wallpaper-wrapper')
            setDailyDialog(false)
            //setOpenTop(false)
        }
    }, [props.token])


    useEffect(() => {
        if (selected !== -1)
            setVisible(false)
    }, [selected])

    useEffect(() => {
        if (!visible)
            setTimeout(() => setIndex(selected), 900)
        else
            setSelected(-1)
    }, [visible])

    useEffect(() => {
        setVisible(true)
        if(id !== null)
            clearTimeout(id)
        setId(setTimeout(() => rightClick(), 10000))
    }, [index])

    useEffect(() => {
        if(props.token !== '') {
            getUsersDir(props.token, 0, 5, value, 'DESC', props.idiom.idiom).then(
                response => {
                    setUsers(response.data.content)
                }
            )
        }
    }, [props.token])


    useEffect(() => {
        if(props.token !== '') {
            getDailyPath(props.token, props.idiom.idiom).then(
                response => {
                    setDaily(response.data)
                    console.log(response.data)
                }
            )
        }
    }, [props.token,dailyDialog])





    const getDiff = (diff: number) => {
        switch (diff) {
            case 1:
                return props.idiom.path.diffEasy
            case 2:
                return props.idiom.path.diffMedium
            case 3:
                return props.idiom.path.diffHard

        }
    }

    const asString = (array: string[]): string => {
        let result: string = ''
        array.forEach((s) => {
            result += s + ', '
        })
        result = result.substring(0, result.length - 2)
        return result
    }

    const handleButton = (id: number) => {
        props.history.push(GeneralServices.paths.map + "/" + id)
    }

    const showTop = () =>{
        if(openTop){
            setOpenTop(false)
            setWallpaper('wallpaper-wrapper')
        }
        else {
            setOpenTop(true)
            setWallpaper('session-wallpaper-wrapper')
        }

    }

    const nextPhoto = (p: number) =>{
        if(daily !== undefined && daily.photos !== undefined) {
            let n = daily.photos.length
            if (p < 0)
                setCardPhoto(n - 1)
            else if (p === n)
                setCardPhoto(0)
            else
                setCardPhoto(p)
        }
    }

    return (
        <div className='homepage-wrapper'>

            {daily !== undefined ?
                <Dialog open={dailyDialog} keepMounted onClose={() => setDailyDialog(false)} className='daily-dialog-wrapper' >
                    <DialogTitle><h4>{props.idiom.homepage.trail}</h4></DialogTitle>
                    <DialogContent className='daily-card-dialog-content'>
                <Card className='daily-card-wrapper'>
                    <CardHeader
                        avatar={
                            <Avatar aria-label="recipe" className='daily-card-header-avatar-wrapper'
                                    style={{backgroundColor: "#3e8e41"}}>
                                {daily.owner.charAt(0)}
                            </Avatar>
                        }
                        title={
                            <h6 className='daily-card-header-title-wrapper'>
                                {daily.title}
                            </h6>
                        }
                        subheader={daily.owner}
                    >
                    </CardHeader>
                    <CardMedia className='daily-card-media' title={daily.title}
                               image={daily.photos !== undefined ? daily.photos[cardPhoto] : Logotipo}/>
                    <CardContent className='daily-card-content-wrapper'>
                        <div className='daily-card-content-arrows'>
                        <IoIosArrowBack  onClick={()=>nextPhoto(cardPhoto-1)}/>
                        <IoIosArrowForward  onClick={()=>nextPhoto(cardPhoto+1)}/>
                        </div>

                        <div className='daily-card-details-wrapper'>{daily.description}</div>

                        <Collapse in={expanded} unmountOnExit>
                            <CardContent>
                                <div className='daily-card-diff-wrapper'>
                                    <b>{props.idiom.path.topics}: </b>
                                    {asString(daily.topics)}<p/>
                                    {daily.euclidean !== undefined ?
                                        <>
                                            <b>{props.idiom.path.distance}: </b>
                                            {daily.euclidean.toFixed(2)} km
                                            <p/>
                                        </>
                                        :
                                        null}
                                    {daily.rating !== undefined ?
                                        <>
                                            <b>{props.idiom.path.rating}: </b> {daily.rating} <p/>
                                        </>
                                        : null}
                                    <b>{props.idiom.path.difficulty}: </b> {getDiff(daily.diff)}<p/></div>
                            </CardContent>
                        </Collapse>
                        <IconButton className='daily-card-content-collapse-button'
                                    onClick={()=>setExpanded(!expanded)}
                                    aria-expanded={expanded}
                                    aria-label="show more">
                            {expanded ? <MdExpandLess/> : <MdExpandMore/>}
                        </IconButton>
                    </CardContent>
                    <CardActions disableSpacing className='daily-card-actions-wrapper'>
                        <Button className='daily-go-button-wrapper'
                                onClick={() => handleButton(daily.id)}><MdExplore className='daily-icon-button'/>
                            {props.idiom.path.open}</Button>
                    </CardActions>
                </Card>
                </DialogContent>
                    <DialogActions>
                        <Button variant="contained" style={{backgroundColor: "#3e8e41"}}
                                onClick={() => setDailyDialog(false)}>{props.idiom.leaderboard.close}</Button>
                    </DialogActions>
                </Dialog>
                :null}

            <Animated className={wallpaper} animationIn="fadeIn" animationInDuration={1000}
                      animationOutDuration={1000} animationOut="fadeOut" isVisible={visible}>
                <div style={{width: '100%', height: '100%'}}>

                    <img src={imgs[index]} style={{width: '100%', height: '100%'}}/>
                    <span onClick={leftClick} className='left-arrow-wrapper'><MdKeyboardArrowLeft/></span>
                    <span onClick={rightClick} className='right-arrow-wrapper'><MdKeyboardArrowRight/></span>
                    <span className='img-title-wrapper'>{props.idiom.homepage.slideTitle[index]}</span>
                    <span className='img-description-wrapper'>{props.idiom.homepage.slideText[index]}</span>
                    <div className='flex-wrapper'>
                        {imgs.map((img, i) => <div style={i === index ? {backgroundColor: 'black'} : undefined} onClick={() => select(i)}/>)}
                    </div>
                </div>
            </Animated>

            {props.token !== '' && users.length !==0 && openTop ?
                <>

                    <div className='homepage-top-users-wrapper'>
                        <div className='homepage-user-wrapper'>
                            <Badge style={{ transform:"scale(3)"}}
                                   overlap="circle"
                                   anchorOrigin={{
                                       vertical: 'top',
                                       horizontal: 'right',
                                   }}
                                   badgeContent={<FaCrown className='first-place-user'/> }
                            >
                                <Avatar style={{  border: "0.05vh solid #3e8e41"}} src={users[0].photo} />
                            </Badge>
                            <p className='homepage-podium-names'>{users[0].username}</p>
                        </div>
                        <div className='homepage-user-wrapper'>
                            <Badge badgeContent={'2º'} color="error" style={{marginTop:"-14px"}}>
                            <Avatar className='homepage-avatar' style={{ transform:"scale(2.5)", marginTop:"24px"}} src={users[1].photo}/>
                            </Badge>
                            <p className='homepage-podium-names' style={{marginTop: '35px'}}>{users[1].username}</p>
                        </div>
                        <div className='homepage-user-wrapper'>
                            <Badge badgeContent={'3º'} color="error" style={{marginTop:"-12px"}}>
                                <Avatar className='homepage-avatar'  style={{ transform:"scale(2)", marginTop:"12px"}} src={users[2].photo}/>
                            </Badge>

                            <p className='homepage-podium-names'  style={{marginTop: '25px'}} >{users[2].username}</p>
                        </div>
                        <Button variant="contained" style={{backgroundColor: "#3e8e41"}}
                                onClick={() => setDailyDialog(true)}>{props.idiom.homepage.trail}</Button>
                    </div>


                </>
                : null
            }
        </div>
    )
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
